package kz.ku.assistant.domain;

import lombok.Data;
import java.util.List;

@Data
public class AnalysisResult {
    private String fileName;
    private String language;
    private int lineCount;
    private List<Issue> syntaxIssues;
    private List<Issue> styleIssues;
    private ComplexityMetrics complexityMetrics;
    private List<String> recommendations;
    private double score;

    @Data
    public static class ComplexityMetrics {
        private int totalLines;
        private int loopCount;
        private int conditionCount;
        private int cyclomaticComplexity;
    }
}