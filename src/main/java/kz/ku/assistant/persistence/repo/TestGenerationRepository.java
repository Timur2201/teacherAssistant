package kz.ku.assistant.persistence.repo;

import kz.ku.assistant.persistence.entity.TestGeneration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestGenerationRepository extends JpaRepository<TestGeneration, Long> {
    List<TestGeneration> findTop50ByOrderByCreatedAtDesc();
    List<TestGeneration> findTop50ByTopicContainingIgnoreCaseOrderByCreatedAtDesc(String topic);
}
