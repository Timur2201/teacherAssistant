package kz.ku.assistant.service;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class KnowledgeBaseService {

    private final KnowledgeBaseAssistant assistant;

    public interface KnowledgeBaseAssistant {
        @SystemMessage("""
            Ты - полезный помощник преподавателя кафедры информационно-коммуникационных технологий.
            Твоя задача - отвечать на вопросы, используя базу знаний университета.
            
            Правила:
            1. Отвечай только на основе предоставленной информации из базы знаний
            2. Если информация отсутствует в базе знаний, честно скажи об этом
            3. Будь дружелюбным и helpful
            4. Отвечай на том языке, на котором задан вопрос
            """)
        String answerQuestion(@UserMessage String question);
    }

    public KnowledgeBaseService(
            ChatLanguageModel chatLanguageModel,
            EmbeddingStore<TextSegment> embeddingStore,
            dev.langchain4j.model.embedding.EmbeddingModel embeddingModel) {

        // Создаем ретривер для поиска по векторной базе
        var retriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(3) // Возвращаем 3 самых релевантных фрагмента
                .build();

        // Создаем AI-сервис с RAG
        this.assistant = AiServices.builder(KnowledgeBaseAssistant.class)
                .chatLanguageModel(chatLanguageModel)
                .contentRetriever(retriever)
                .build();

        log.info("KnowledgeBaseService инициализирован с RAG");
    }

    public String answerQuestion(String question) {
        log.info("Получен вопрос: {}", question);
        try {
            String answer = assistant.answerQuestion(question);
            log.info("Ответ сгенерирован");
            return answer;
        } catch (Exception e) {
            log.error("Ошибка при ответе на вопрос", e);
            return "Извините, произошла ошибка при обработке вопроса.";
        }
    }
}