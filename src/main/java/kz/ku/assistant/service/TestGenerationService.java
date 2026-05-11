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
public class TestGenerationService {

    private final TestGeneratorAgent agent;

    public interface TestGeneratorAgent {
        @SystemMessage("""
            Ты - опытный преподаватель университета по специальности Информационные системы.
            Твоя задача - генерировать качественные тестовые вопросы для проверки знаний студентов.
            
            Правила генерации:
            1. Каждый вопрос должен иметь 5 вариантов ответа (A, B, C, D, E)
            2. Только один вариант должен быть правильным
            3. В конце каждого вопроса укажи правильный ответ
            4. Вопросы должны проверять понимание темы, а не просто воспроизведение фактов
            5. Используй понятный и четкий язык
            
            Формат вывода:
            Вопрос 1: [текст вопроса]
            A) [вариант A]
            B) [вариант B]
            C) [вариант C]
            D) [вариант D]
            E) [вариант E]
            Правильный ответ: [буква]
            
            Вопрос 2: ...
            """)
        @UserMessage("Сгенерируй {{count}} тестовых вопросов по теме '{{topic}}' с уровнем сложности '{{difficulty}}'.")
        String generateTests(
                @V("topic") String topic,
                @V("count") int count,
                @V("difficulty") String difficulty
        );
    }

    public TestGenerationService(ChatLanguageModel chatLanguageModel) {
        this.agent = AiServices.create(TestGeneratorAgent.class, chatLanguageModel);
        log.info("TestGenerationService инициализирован");
    }

    public Mono<String> generateTests(String topic, int count, String difficulty) {
        log.info("Генерация {} тестов по теме '{}' (сложность: {})", count, topic, difficulty);

        return Mono.fromCallable(() -> {
                    try {
                        return agent.generateTests(topic, count, difficulty);
                    } catch (Exception e) {
                        log.error("Ошибка при генерации тестов", e);
                        return "Извините, произошла ошибка при генерации тестов. Пожалуйста, попробуйте позже.";
                    }
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}