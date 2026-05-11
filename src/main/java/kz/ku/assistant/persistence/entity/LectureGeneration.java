package kz.ku.assistant.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "lecture_generations")
public class LectureGeneration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String topic;

    @Lob
    @Column(nullable = false)
    private String lectureText;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public Long getId() {
        return id;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getLectureText() {
        return lectureText;
    }

    public void setLectureText(String lectureText) {
        this.lectureText = lectureText;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
