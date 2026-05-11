package kz.ku.assistant.controller;

import kz.ku.assistant.service.LectureGenerationService;
import kz.ku.assistant.persistence.service.PersistenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

@Slf4j
@Controller
public class LectureController {

    private final LectureGenerationService lectureGenerationService;
    private final PersistenceService persistenceService;

    public LectureController(LectureGenerationService lectureGenerationService,
                             PersistenceService persistenceService) {
        this.lectureGenerationService = lectureGenerationService;
        this.persistenceService = persistenceService;
    }

    @GetMapping("/generate-lecture")
    public String showLectureForm() {
        return "generate-lecture";
    }

    @PostMapping("/generate-lecture")
    public String generateLecture(@RequestParam String topic, Model model) {
        model.addAttribute("topic", topic);

        try {
            String lecture = lectureGenerationService.generateLecture(topic).block();
            model.addAttribute("lecture", lecture);
            persistenceService.saveLecture(topic, lecture);
        } catch (Exception e) {
            log.error("Ошибка при генерации лекции", e);
            model.addAttribute("error", "Не удалось сгенерировать лекцию. Попробуйте позже.");
        }

        return "generate-lecture";
    }

    @PostMapping("/generate-lecture/download")
    public ResponseEntity<byte[]> downloadLecture(
            @RequestParam String topic,
            @RequestParam String lecture,
            @RequestParam(defaultValue = "txt") String format) {

        String safeTopic = toSafeFilename(topic);
        String baseName = safeTopic.isBlank() ? "lecture" : "lecture-" + safeTopic;

        if ("docx".equalsIgnoreCase(format)) {
            byte[] bytes = buildDocx(topic, lecture);
            String filename = baseName + ".docx";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                    .contentLength(bytes.length)
                    .body(bytes);
        }

        byte[] bytes = lecture.getBytes(StandardCharsets.UTF_8);
        String filename = baseName + ".txt";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/plain; charset=UTF-8"))
                .contentLength(bytes.length)
                .body(bytes);
    }

    private String toSafeFilename(String value) {
        if (value == null) {
            return "";
        }
        return value
                .trim()
                .replaceAll("[\\\\/:*?\"<>|]+", "-")
                .replaceAll("\\s+", "_");
    }

    private byte[] buildDocx(String topic, String lecture) {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            if (topic != null && !topic.isBlank()) {
                XWPFParagraph title = document.createParagraph();
                title.createRun().setText("Лекция: " + topic.trim());
                document.createParagraph();
            }

            for (String line : lecture.split("\\R")) {
                XWPFParagraph paragraph = document.createParagraph();
                paragraph.createRun().setText(line);
            }

            document.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("Ошибка при формировании DOCX", e);
            return lecture.getBytes(StandardCharsets.UTF_8);
        }
    }
}
