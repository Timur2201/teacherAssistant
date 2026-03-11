package kz.ku.assistant.controller;

import kz.ku.assistant.service.LectureGenerationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@Controller
public class LectureController {

    private final LectureGenerationService lectureGenerationService;

    public LectureController(LectureGenerationService lectureGenerationService) {
        this.lectureGenerationService = lectureGenerationService;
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
        } catch (Exception e) {
            log.error("Ошибка при генерации лекции", e);
            model.addAttribute("error", "Не удалось сгенерировать лекцию. Попробуйте позже.");
        }

        return "generate-lecture";
    }
}
