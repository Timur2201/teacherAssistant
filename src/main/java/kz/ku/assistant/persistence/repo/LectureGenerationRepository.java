package kz.ku.assistant.persistence.repo;

import kz.ku.assistant.persistence.entity.LectureGeneration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LectureGenerationRepository extends JpaRepository<LectureGeneration, Long> {
    List<LectureGeneration> findTop50ByOrderByCreatedAtDesc();
    List<LectureGeneration> findTop50ByTopicContainingIgnoreCaseOrderByCreatedAtDesc(String topic);
}
