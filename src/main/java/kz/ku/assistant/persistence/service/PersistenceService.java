package kz.ku.assistant.persistence.service;

import kz.ku.assistant.domain.AnalysisResult;
import kz.ku.assistant.domain.Issue;
import kz.ku.assistant.persistence.entity.AskInteraction;
import kz.ku.assistant.persistence.entity.CodeAnalysis;
import kz.ku.assistant.persistence.entity.LectureGeneration;
import kz.ku.assistant.persistence.entity.TestGeneration;
import kz.ku.assistant.persistence.repo.AskInteractionRepository;
import kz.ku.assistant.persistence.repo.CodeAnalysisRepository;
import kz.ku.assistant.persistence.repo.LectureGenerationRepository;
import kz.ku.assistant.persistence.repo.TestGenerationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PersistenceService {

    private final TestGenerationRepository testGenerationRepository;
    private final LectureGenerationRepository lectureGenerationRepository;
    private final AskInteractionRepository askInteractionRepository;
    private final CodeAnalysisRepository codeAnalysisRepository;

    public PersistenceService(
            TestGenerationRepository testGenerationRepository,
            LectureGenerationRepository lectureGenerationRepository,
            AskInteractionRepository askInteractionRepository,
            CodeAnalysisRepository codeAnalysisRepository) {
        this.testGenerationRepository = testGenerationRepository;
        this.lectureGenerationRepository = lectureGenerationRepository;
        this.askInteractionRepository = askInteractionRepository;
        this.codeAnalysisRepository = codeAnalysisRepository;
    }

    public void saveTestGeneration(String topic, int count, String difficulty, String result) {
        TestGeneration entity = new TestGeneration();
        entity.setTopic(topic);
        entity.setCount(count);
        entity.setDifficulty(difficulty);
        entity.setResultText(result);
        testGenerationRepository.save(entity);
    }

    public void saveLecture(String topic, String lecture) {
        LectureGeneration entity = new LectureGeneration();
        entity.setTopic(topic);
        entity.setLectureText(lecture);
        lectureGenerationRepository.save(entity);
    }

    public void saveAskInteraction(String question, String answer) {
        AskInteraction entity = new AskInteraction();
        entity.setQuestion(question);
        entity.setAnswer(answer);
        askInteractionRepository.save(entity);
    }

    public void saveCodeAnalysis(AnalysisResult result, String sourceCode) {
        CodeAnalysis entity = new CodeAnalysis();
        entity.setFileName(result.getFileName());
        entity.setLanguage(result.getLanguage());
        entity.setLineCount(result.getLineCount());

        int syntaxCount = result.getSyntaxIssues() != null ? result.getSyntaxIssues().size() : 0;
        int styleCount = result.getStyleIssues() != null ? result.getStyleIssues().size() : 0;
        entity.setSyntaxIssueCount(syntaxCount);
        entity.setStyleIssueCount(styleCount);

        if (result.getComplexityMetrics() != null) {
            entity.setCyclomaticComplexity(result.getComplexityMetrics().getCyclomaticComplexity());
        }

        entity.setScore(result.getScore());
        entity.setIssuesText(buildIssuesText(result.getSyntaxIssues(), result.getStyleIssues()));
        entity.setRecommendationsText(buildRecommendationsText(result.getRecommendations()));
        entity.setSourceCode(sourceCode);

        codeAnalysisRepository.save(entity);
    }

    private String buildIssuesText(List<Issue> syntaxIssues, List<Issue> styleIssues) {
        StringBuilder builder = new StringBuilder();
        if (syntaxIssues != null && !syntaxIssues.isEmpty()) {
            builder.append("Syntax issues:\n");
            for (Issue issue : syntaxIssues) {
                builder.append("Line ").append(issue.getLine()).append(": ")
                        .append(issue.getMessage()).append("\n");
            }
            builder.append("\n");
        }
        if (styleIssues != null && !styleIssues.isEmpty()) {
            builder.append("Style issues:\n");
            for (Issue issue : styleIssues) {
                builder.append("Line ").append(issue.getLine()).append(": ")
                        .append(issue.getMessage()).append("\n");
            }
        }
        return builder.toString().trim();
    }

    private String buildRecommendationsText(List<String> recommendations) {
        if (recommendations == null || recommendations.isEmpty()) {
            return "";
        }
        return recommendations.stream()
                .map(String::trim)
                .collect(Collectors.joining("\n"));
    }
}
