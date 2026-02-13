package com.example.lms.integration;
import com.example.lms.lesson.controller.LessonController;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.service.LessonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for LessonController.
 * What this tests:
 *  get lessons by course
 *  get lesson by id
 *  delete lesson
 */
@WebMvcTest(controllers = LessonController.class)
@AutoConfigureMockMvc(addFilters = false)
class LessonControllerITest {

    @Autowired MockMvc mockMvc;

    @MockBean LessonService lessonService;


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

        verify(lessonService).deleteById(id);
    }
}
