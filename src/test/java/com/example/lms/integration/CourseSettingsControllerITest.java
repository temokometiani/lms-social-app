package com.example.lms.integration;
import com.example.lms.course.dto.request.CourseSettingsRequestDto;
import com.example.lms.course.dto.response.CourseSettingsResponseDto;
import com.example.lms.course.service.in.CourseSettingsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for CourseSettingsController
 * What this tests:
 *  nested route: /api/v1/courses/{courseId}/settings
 *  GET returns settings
 *  PUT upserts settings
 *  validation check (400)
 */
@WebMvcTest(controllers = com.example.lms.course.controller.CourseSettingsController.class)
class CourseSettingsControllerITest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean CourseSettingsService courseSettingsService;

    @Test
    void get_returns200() throws Exception {
        UUID courseId = UUID.randomUUID();

        CourseSettingsResponseDto response = CourseSettingsResponseDto.builder()
                .courseId(courseId)
                .startDate(LocalDateTime.now().plusDays(1))
                .build();

        when(courseSettingsService.getByCourseId(courseId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/courses/{courseId}/settings", courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(courseId.toString()));

        verify(courseSettingsService).getByCourseId(courseId);
    }

    @Test
    void upsert_returns200() throws Exception {
        UUID courseId = UUID.randomUUID();

        CourseSettingsRequestDto request = CourseSettingsRequestDto.builder()
                .startDate(LocalDateTime.now().plusDays(1))
                .build();

        CourseSettingsResponseDto response = CourseSettingsResponseDto.builder()
                .courseId(courseId)
                .startDate(request.getStartDate())
                .build();

        when(courseSettingsService.upsert(eq(courseId), any(CourseSettingsRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/courses/{courseId}/settings", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(courseId.toString()));

        verify(courseSettingsService).upsert(eq(courseId), any(CourseSettingsRequestDto.class));
    }

    @Test
    void upsert_whenInvalid_returns400() throws Exception {
        UUID courseId = UUID.randomUUID();

        // Example invalid JSON: missing required fields.
        // Adjust based on  DTO annotations.
        String invalidJson = "{}";

        mockMvc.perform(put("/api/v1/courses/{courseId}/settings", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(courseSettingsService);
    }
}
