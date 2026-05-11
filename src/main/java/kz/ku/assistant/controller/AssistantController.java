package kz.ku.assistant.controller;

import kz.ku.assistant.domain.TestRequest;
import kz.ku.assistant.domain.AnalysisResult;
import kz.ku.assistant.persistence.service.PersistenceService;
import kz.ku.assistant.service.TestGenerationService;
import kz.ku.assistant.service.KnowledgeBaseService;
import kz.ku.assistant.service.analyzer.CodeAnalyzerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
public class AssistantController {

    private final TestGenerationService testGenerationService;
    private final CodeAnalyzerService codeAnalyzerService;
    private final KnowledgeBaseService knowledgeBaseService;
    private final PersistenceService persistenceService;

    public AssistantController(
            TestGenerationService testGenerationService,
            CodeAnalyzerService codeAnalyzerService,
            KnowledgeBaseService knowledgeBaseService,
            PersistenceService persistenceService) {
        this.testGenerationService = testGenerationService;
        this.codeAnalyzerService = codeAnalyzerService;
        this.knowledgeBaseService = knowledgeBaseService;
        this.persistenceService = persistenceService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/generate-test")
    public String generateTestForm() {
        return "generate-test";
    }

    @PostMapping("/generate-test")
    public String generateTest(
            @RequestParam String topic,
            @RequestParam int count,
            @RequestParam String difficulty,
            Model model) {

        model.addAttribute("topic", topic);
        model.addAttribute("count", count);
        model.addAttribute("difficulty", difficulty);

        Mono<String> result = testGenerationService.generateTests(topic, count, difficulty);
        String generated = result.block();
        model.addAttribute("result", generated);
        persistenceService.saveTestGeneration(topic, count, difficulty, generated);

        return "generate-test";
    }

    @GetMapping("/analyze-code")
    public String analyzeCodeForm() {
        return "analyze-code";
    }

    @PostMapping("/analyze-code")
    public String analyzeCode(
            @RequestParam("file") MultipartFile file,
            @RequestParam String language,
            Model model) {

        try {
            AnalysisResult result = codeAnalyzerService.analyzeCode(file, language);
            model.addAttribute("result", result);
            model.addAttribute("fileName", file.getOriginalFilename());
            persistenceService.saveCodeAnalysis(result, readFileContent(file));
        } catch (IOException e) {
            log.error("Ошибка при анализе файла", e);
            model.addAttribute("error", "Ошибка при чтении файла: " + e.getMessage());
        }

        return "analyze-code";
    }

    @GetMapping("/ask")
    public String askForm() {
        return "ask";
    }

    @PostMapping("/ask")
    public String askQuestion(@RequestParam String question, Model model) {
        log.info("Получен вопрос: {}", question);
        String answer = knowledgeBaseService.answerQuestion(question);
        persistenceService.saveAskInteraction(question, answer);
        model.addAttribute("question", question);
        model.addAttribute("answer", answer);
        return "ask";
    }

    // REST API endpoints для интеграции
    @PostMapping("/api/generate-test")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> generateTestApi(@RequestBody TestRequest request) {
        String result = testGenerationService.generateTests(
                request.getTopic(),
                request.getCount(),
                request.getDifficulty()
        ).block();

        persistenceService.saveTestGeneration(
                request.getTopic(),
                request.getCount(),
                request.getDifficulty(),
                result
        );

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("result", result);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/ask")
    @ResponseBody
    public ResponseEntity<Map<String, String>> askApi(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        String answer = knowledgeBaseService.answerQuestion(question);
        persistenceService.saveAskInteraction(question, answer);

        Map<String, String> response = new HashMap<>();
        response.put("answer", answer);

        return ResponseEntity.ok(response);
    }

    private String readFileContent(MultipartFile file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }
}
