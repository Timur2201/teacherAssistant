package kz.ku.assistant.persistence.repo;

import kz.ku.assistant.persistence.entity.CodeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodeAnalysisRepository extends JpaRepository<CodeAnalysis, Long> {
    List<CodeAnalysis> findTop50ByOrderByCreatedAtDesc();
    List<CodeAnalysis> findTop50ByFileNameContainingIgnoreCaseOrLanguageContainingIgnoreCaseOrderByCreatedAtDesc(
            String fileName,
            String language
    );
}
