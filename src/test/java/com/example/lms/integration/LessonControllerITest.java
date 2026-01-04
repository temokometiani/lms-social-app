package com.example.lms.integration;
import com.example.lms.course.dto.request.LessonRequestDto;
import com.example.lms.course.dto.response.LessonResponseDto;
import com.example.lms.course.service.in.LessonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for LessonController.
 * What this tests:
 *  get lessons by course
 *  get lesson by id
 *  delete lesson
 *  validation failure case
 */
@WebMvcTest(controllers = com.example.lms.course.controller.LessonController.class)
class LessonControllerITest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean LessonService lessonService;


    @Test
    void create_whenInvalid_returns400() throws Exception {
        UUID courseId = UUID.randomUUID();

        // Example invalid: empty title
        String invalidJson = """
                { "title": "", "description": "x" }
                """;

        mockMvc.perform(post("/api/v1/courses/{courseId}/lessons", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lessonService);
    }

    @Test
    void getByCourse_returns200_andList() throws Exception {
        UUID courseId = UUID.randomUUID();

        LessonResponseDto l1 = LessonResponseDto.builder().id(UUID.randomUUID()).title("A").build();
        LessonResponseDto l2 = LessonResponseDto.builder().id(UUID.randomUUID()).title("B").build();

        when(lessonService.getByCourseId(courseId)).thenReturn(List.of(l1, l2));

        mockMvc.perform(get("/api/v1/courses/{courseId}/lessons", courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("A"))
                .andExpect(jsonPath("$[1].title").value("B"));

        verify(lessonService).getByCourseId(courseId);
    }

    @Test
    void getById_returns200() throws Exception {
        UUID id = UUID.randomUUID();

        LessonResponseDto response = LessonResponseDto.builder()
                .id(id)
                .title("Intro")
                .build();

        when(lessonService.getById(id)).thenReturn(response);

        mockMvc.perform(get("/api/v1/lessons/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Intro"));

        verify(lessonService).getById(id);
    }

    @Test
    void delete_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/lessons/{id}", id))
                .andExpect(status().isNoContent());

        verify(lessonService).delete(id);
    }
}
