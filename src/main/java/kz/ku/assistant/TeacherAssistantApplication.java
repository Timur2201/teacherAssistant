package kz.ku.assistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TeacherAssistantApplication {
    public static void main(String[] args) {
        SpringApplication.run(TeacherAssistantApplication.class, args);
    }
}