package kz.ku.assistant.service;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
public class LectureGenerationService {

    private final LectureGeneratorAgent agent;

    public interface LectureGeneratorAgent {
        @SystemMessage("""
            Ты — преподаватель университета. Сгенерируй качественную лекцию по заданной теме.
            Пиши на том языке, на котором задана тема; если язык неясен — используй русский.

            Требования:
            1) Дай краткие цели обучения (3-5 пунктов).
            2) Составь план лекции (5-8 пунктов).
            3) Раскрой тему структурированно, с подзаголовками.
            4) Добавь 2-3 примера или кейса.
            5) В конце — 5 вопросов для самопроверки.

            Формат:
            Название: ...
            Цели обучения:
            - ...
            План:
            - ...
            Лекция:
            1. ...
            2. ...
            Примеры:
            - ...
            Вопросы для самопроверки:
            1) ...
            """)
        @UserMessage("Сгенерируй лекцию по теме: {{topic}}")
        String generateLecture(@V("topic") String topic);
    }

    public LectureGenerationService(ChatLanguageModel chatLanguageModel) {
        this.agent = AiServices.create(LectureGeneratorAgent.class, chatLanguageModel);
        log.info("LectureGenerationService инициализирован");
    }

    public Mono<String> generateLecture(String topic) {
        log.info("Генерация лекции по теме '{}'", topic);

        return Mono.fromCallable(() -> {
                    try {
                        return agent.generateLecture(topic);
                    } catch (Exception e) {
                        log.error("Ошибка при генерации лекции", e);
                        return "Извините, произошла ошибка при генерации лекции. Попробуйте позже.";
                    }
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
