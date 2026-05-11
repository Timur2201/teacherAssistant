package kz.ku.assistant.controller;

import kz.ku.assistant.service.LectureGenerationService;
import kz.ku.assistant.persistence.service.PersistenceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = LectureController.class)
class LectureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LectureGenerationService lectureGenerationService;

    @MockBean
    private PersistenceService persistenceService;

    @Test
    void downloadLecture_txt_returnsAttachment() throws Exception {
        String topic = "SQL Basics";
        String lecture = "Line 1\nLine 2";

        byte[] content = mockMvc.perform(post("/generate-lecture/download")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("topic", topic)
                        .param("lecture", lecture)
                        .param("format", "txt"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("lecture-SQL_Basics.txt")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(content).isNotEmpty();
    }

    @Test
    void downloadLecture_docx_returnsAttachment() throws Exception {
        String topic = "Java OOP";
        String lecture = "Intro\nEncapsulation";

        byte[] content = mockMvc.perform(post("/generate-lecture/download")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("topic", topic)
                        .param("lecture", lecture)
                        .param("format", "docx"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("lecture-Java_OOP.docx")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(content).isNotEmpty();
    }
}
