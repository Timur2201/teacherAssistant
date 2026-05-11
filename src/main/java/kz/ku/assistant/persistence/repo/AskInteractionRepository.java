package kz.ku.assistant.persistence.repo;

import kz.ku.assistant.persistence.entity.AskInteraction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AskInteractionRepository extends JpaRepository<AskInteraction, Long> {
    List<AskInteraction> findTop50ByOrderByCreatedAtDesc();
    List<AskInteraction> findTop50ByQuestionContainingIgnoreCaseOrAnswerContainingIgnoreCaseOrderByCreatedAtDesc(
            String question,
            String answer
    );
}
