package kz.ku.assistant.controller;

import kz.ku.assistant.persistence.repo.AskInteractionRepository;
import kz.ku.assistant.persistence.repo.CodeAnalysisRepository;
import kz.ku.assistant.persistence.repo.LectureGenerationRepository;
import kz.ku.assistant.persistence.repo.TestGenerationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {

    private final TestGenerationRepository testGenerationRepository;
    private final LectureGenerationRepository lectureGenerationRepository;
    private final AskInteractionRepository askInteractionRepository;
    private final CodeAnalysisRepository codeAnalysisRepository;

    public AdminController(
            TestGenerationRepository testGenerationRepository,
            LectureGenerationRepository lectureGenerationRepository,
            AskInteractionRepository askInteractionRepository,
            CodeAnalysisRepository codeAnalysisRepository) {
        this.testGenerationRepository = testGenerationRepository;
        this.lectureGenerationRepository = lectureGenerationRepository;
        this.askInteractionRepository = askInteractionRepository;
        this.codeAnalysisRepository = codeAnalysisRepository;
    }

    @GetMapping("/admin")
    public String admin(
            @RequestParam(required = false) String testQuery,
            @RequestParam(required = false) String lectureQuery,
            @RequestParam(required = false) String askQuery,
            @RequestParam(required = false) String codeQuery,
            Model model) {

        if (hasText(testQuery)) {
            model.addAttribute("tests", testGenerationRepository
                    .findTop50ByTopicContainingIgnoreCaseOrderByCreatedAtDesc(testQuery));
        } else {
            model.addAttribute("tests", testGenerationRepository.findTop50ByOrderByCreatedAtDesc());
        }

        if (hasText(lectureQuery)) {
            model.addAttribute("lectures", lectureGenerationRepository
                    .findTop50ByTopicContainingIgnoreCaseOrderByCreatedAtDesc(lectureQuery));
        } else {
            model.addAttribute("lectures", lectureGenerationRepository.findTop50ByOrderByCreatedAtDesc());
        }

        if (hasText(askQuery)) {
            model.addAttribute("asks", askInteractionRepository
                    .findTop50ByQuestionContainingIgnoreCaseOrAnswerContainingIgnoreCaseOrderByCreatedAtDesc(askQuery, askQuery));
        } else {
            model.addAttribute("asks", askInteractionRepository.findTop50ByOrderByCreatedAtDesc());
        }

        if (hasText(codeQuery)) {
            model.addAttribute("analyses", codeAnalysisRepository
                    .findTop50ByFileNameContainingIgnoreCaseOrLanguageContainingIgnoreCaseOrderByCreatedAtDesc(codeQuery, codeQuery));
        } else {
            model.addAttribute("analyses", codeAnalysisRepository.findTop50ByOrderByCreatedAtDesc());
        }

        model.addAttribute("testQuery", testQuery);
        model.addAttribute("lectureQuery", lectureQuery);
        model.addAttribute("askQuery", askQuery);
        model.addAttribute("codeQuery", codeQuery);
        return "admin";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
