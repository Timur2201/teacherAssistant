package kz.ku.assistant.service.analyzer;

import kz.ku.assistant.domain.AnalysisResult;
import kz.ku.assistant.domain.Issue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Service
public class CodeAnalyzerService {

    private static final int MAX_LINE_LENGTH = 100;

    public AnalysisResult analyzeCode(MultipartFile file, String language) throws IOException {
        log.info("Анализ файла: {}, язык: {}", file.getOriginalFilename(), language);

        String code = readFileContent(file);
        String[] lines = code.split("\\R");

        AnalysisResult result = new AnalysisResult();
        result.setFileName(file.getOriginalFilename());
        result.setLanguage(language);
        result.setLineCount(lines.length);

        List<Issue> syntaxIssues = analyzeSyntax(lines, language);
        result.setSyntaxIssues(syntaxIssues);

        List<Issue> styleIssues = analyzeStyle(lines);
        result.setStyleIssues(styleIssues);

        AnalysisResult.ComplexityMetrics metrics = analyzeComplexity(lines);
        result.setComplexityMetrics(metrics);

        List<String> recommendations = generateRecommendations(syntaxIssues, styleIssues, metrics);
        result.setRecommendations(recommendations);

        double score = calculateScore(syntaxIssues.size(), styleIssues.size(), metrics.getCyclomaticComplexity());
        result.setScore(score);

        log.info("Анализ завершен. Оценка: {}/10", score);
        return result;
    }

    private String readFileContent(MultipartFile file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    private List<Issue> analyzeSyntax(String[] lines, String language) {
        List<Issue> issues = new ArrayList<>();

        int parenBalance = 0;
        int braceBalance = 0;
        boolean inBlockComment = false;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            int lineNum = i + 1;
            String trimmed = line.trim();

            if (inBlockComment) {
                if (trimmed.contains("*/")) {
                    inBlockComment = false;
                }
                continue;
            }

            if (trimmed.startsWith("/*")) {
                if (!trimmed.contains("*/")) {
                    inBlockComment = true;
                }
                continue;
            }

            if (trimmed.startsWith("//") || trimmed.startsWith("*")) {
                continue;
            }

            // Проверка на незакрытые кавычки
            if (countChar(line, '"') % 2 != 0) {
                issues.add(new Issue(lineNum, "SYNTAX",
                        "Нечетное количество кавычек"));
            }

            parenBalance += countChar(line, '(') - countChar(line, ')');
            if (parenBalance < 0) {
                issues.add(new Issue(lineNum, "SYNTAX",
                        "Лишняя закрывающая скобка ')'"));
                parenBalance = 0;
            }

            braceBalance += countChar(line, '{') - countChar(line, '}');
            if (braceBalance < 0) {
                issues.add(new Issue(lineNum, "SYNTAX",
                        "Лишняя закрывающая скобка '}'"));
                braceBalance = 0;
            }

            if ("java".equalsIgnoreCase(language)) {
                if (line.contains("System.out.println") && !trimmed.startsWith("//")) {
                    issues.add(new Issue(lineNum, "INFO",
                            "Использование System.out.println. Рекомендуется использовать логгер"));
                }
            }
        }

        if (parenBalance != 0) {
            issues.add(new Issue(lines.length, "SYNTAX",
                    "Несоответствие открывающих и закрывающих скобок ()"));
        }

        if (braceBalance != 0) {
            issues.add(new Issue(lines.length, "SYNTAX",
                    "Несоответствие открывающих и закрывающих скобок {}"));
        }

        return issues;
    }

    private List<Issue> analyzeStyle(String[] lines) {
        List<Issue> issues = new ArrayList<>();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            int lineNum = i + 1;

            if (line.length() > MAX_LINE_LENGTH) {
                issues.add(new Issue(lineNum, "STYLE",
                        String.format("Строка слишком длинная (%d > %d символов)",
                                line.length(), MAX_LINE_LENGTH)));
            }

            if (line.contains("\t")) {
                issues.add(new Issue(lineNum, "STYLE",
                        "Использование табуляции. Рекомендуется использовать пробелы"));
            }

            if (line.endsWith(" ")) {
                issues.add(new Issue(lineNum, "STYLE",
                        "Лишние пробелы в конце строки"));
            }

            if (line.trim().isEmpty() && !line.isEmpty()) {
                issues.add(new Issue(lineNum, "STYLE",
                        "Пустая строка содержит пробелы"));
            }
        }

        return issues;
    }

    private AnalysisResult.ComplexityMetrics analyzeComplexity(String[] lines) {
        AnalysisResult.ComplexityMetrics metrics = new AnalysisResult.ComplexityMetrics();
        metrics.setTotalLines(lines.length);

        int loops = 0;
        int conditions = 0;

        Pattern loopPattern = Pattern.compile("\\b(for|while|do)\\b");
        Pattern conditionPattern = Pattern.compile("\\b(if|else if|switch|case)\\b");

        boolean inBlockComment = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (inBlockComment) {
                if (trimmed.contains("*/")) {
                    inBlockComment = false;
                }
                continue;
            }

            if (trimmed.startsWith("/*")) {
                if (!trimmed.contains("*/")) {
                    inBlockComment = true;
                }
                continue;
            }

            if (trimmed.startsWith("//") || trimmed.startsWith("*")) {
                continue;
            }

            if (loopPattern.matcher(line).find()) {
                loops++;
            }

            if (conditionPattern.matcher(line).find()) {
                conditions++;
            }
        }

        metrics.setLoopCount(loops);
        metrics.setConditionCount(conditions);
        metrics.setCyclomaticComplexity(conditions + loops + 1);

        return metrics;
    }

    private List<String> generateRecommendations(
            List<Issue> syntaxIssues,
            List<Issue> styleIssues,
            AnalysisResult.ComplexityMetrics metrics) {

        List<String> recommendations = new ArrayList<>();

        if (syntaxIssues.isEmpty() && styleIssues.isEmpty()) {
            recommendations.add("Отличная работа! Код соответствует стандартам.");
        } else {
            if (!syntaxIssues.isEmpty()) {
                recommendations.add("Исправьте синтаксические ошибки перед сдачей работы.");
            }

            if (!styleIssues.isEmpty()) {
                recommendations.add("Приведите код в соответствие со стандартами оформления.");
            }

            if (metrics.getCyclomaticComplexity() > 15) {
                recommendations.add("Высокая цикломатическая сложность. Разбейте код на меньшие функции.");
            } else if (metrics.getCyclomaticComplexity() > 10) {
                recommendations.add("Средняя сложность кода. Подумайте над оптимизацией.");
            }

            if (metrics.getLoopCount() > 3) {
                recommendations.add("Много циклов. Проверьте возможность оптимизации.");
            }
        }

        return recommendations;
    }

    private double calculateScore(int syntaxErrors, int styleWarnings, int complexity) {
        double score = 10.0;

        score -= syntaxErrors * 0.5;
        score -= styleWarnings * 0.1;

        if (complexity > 15) {
            score -= 2.0;
        } else if (complexity > 10) {
            score -= 1.0;
        }

        return Math.max(0, Math.min(10, Math.round(score * 10) / 10.0));
    }

    private int countChar(String line, char c) {
        return (int) line.chars().filter(ch -> ch == c).count();
    }
}
