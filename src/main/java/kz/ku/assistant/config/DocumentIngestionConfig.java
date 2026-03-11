package kz.ku.assistant.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configuration
public class DocumentIngestionConfig {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    private final String knowledgeBasePath;

    public DocumentIngestionConfig(
            EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingModel embeddingModel,
            @Value("${app.knowledge-base-path:knowledge-base}") String knowledgeBasePath) {
        this.embeddingStore = embeddingStore;
        this.embeddingModel = embeddingModel;
        this.knowledgeBasePath = knowledgeBasePath;
    }

    @PostConstruct
    public void loadKnowledgeBase() {
        try {
            log.info("Загрузка документов из classpath: {}", knowledgeBasePath);

            List<Document> documents = loadDocumentsFromClasspath(knowledgeBasePath);
            if (documents.isEmpty()) {
                log.warn("Документы не найдены в: {}", knowledgeBasePath);
                return;
            }

            log.info("Загружено документов: {}", documents.size());

            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .documentSplitter(DocumentSplitters.recursive(500, 100))
                    .embeddingModel(embeddingModel)
                    .embeddingStore(embeddingStore)
                    .build();

            ingestor.ingest(documents);
            log.info("База знаний успешно загружена ({} документов)", documents.size());

        } catch (Exception e) {
            log.error("Ошибка при загрузке базы знаний", e);
        }
    }

    private List<Document> loadDocumentsFromClasspath(String basePath) throws Exception {
        String normalizedBase = basePath.endsWith("/") ? basePath.substring(0, basePath.length() - 1) : basePath;
        String pattern = "classpath*:" + normalizedBase + "/**/*";

        Resource[] resources = new PathMatchingResourcePatternResolver().getResources(pattern);
        List<Document> documents = new ArrayList<>();
        TextDocumentParser parser = new TextDocumentParser(StandardCharsets.UTF_8);

        for (Resource resource : resources) {
            if (!resource.isReadable() || resource.getFilename() == null) {
                continue;
            }

            try (InputStream inputStream = resource.getInputStream()) {
                Document document = parser.parse(inputStream);
                document.metadata().add(Document.FILE_NAME, resource.getFilename());
                documents.add(document);
            }
        }

        return documents;
    }
}
