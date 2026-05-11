package kz.ku.assistant.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "code_analyses")
public class CodeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String language;

    private int lineCount;

    private int syntaxIssueCount;

    private int styleIssueCount;

    private int cyclomaticComplexity;

    private double score;

    @Lob
    private String issuesText;

    @Lob
    private String recommendationsText;

    @Lob
    private String sourceCode;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public int getLineCount() {
        return lineCount;
    }

    public void setLineCount(int lineCount) {
        this.lineCount = lineCount;
    }

    public int getSyntaxIssueCount() {
        return syntaxIssueCount;
    }

    public void setSyntaxIssueCount(int syntaxIssueCount) {
        this.syntaxIssueCount = syntaxIssueCount;
    }

    public int getStyleIssueCount() {
        return styleIssueCount;
    }

    public void setStyleIssueCount(int styleIssueCount) {
        this.styleIssueCount = styleIssueCount;
    }

    public int getCyclomaticComplexity() {
        return cyclomaticComplexity;
    }

    public void setCyclomaticComplexity(int cyclomaticComplexity) {
        this.cyclomaticComplexity = cyclomaticComplexity;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getIssuesText() {
        return issuesText;
    }

    public void setIssuesText(String issuesText) {
        this.issuesText = issuesText;
    }

    public String getRecommendationsText() {
        return recommendationsText;
    }

    public void setRecommendationsText(String recommendationsText) {
        this.recommendationsText = recommendationsText;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
