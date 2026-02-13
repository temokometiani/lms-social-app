package com.example.lms.integration;

import com.example.lms.student.dto.request.EnrollmentRequestDto;
import com.example.lms.student.dto.response.EnrollmentResponseDto;
import com.example.lms.student.service.EnrollmentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for EnrollmentController.
 *
 * What this tests:
 * POST /api/v1/enrollments returns 201 + json
 * validation failure returns 400
 */
@WebMvcTest(controllers = com.example.lms.student.controller.EnrollmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class EnrollmentControllerITest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean EnrollmentService enrollmentService;

    @Test
    void enrollAndPay_returns201() throws Exception {
        EnrollmentRequestDto request = EnrollmentRequestDto.builder()
                .studentId(UUID.randomUUID())
                .courseId(UUID.randomUUID())
                .build();

        EnrollmentResponseDto response = EnrollmentResponseDto.builder()
                .studentId(request.getStudentId())
                .courseId(request.getCourseId())
                .studentName("John Doe")
                .courseTitle("DPT")
                .enrolledAt(LocalDateTime.now())
                .build();

        when(enrollmentService.enrollAndPay(any(EnrollmentRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(request.getStudentId().toString()))
                .andExpect(jsonPath("$.courseId").value(request.getCourseId().toString()));

        verify(enrollmentService).enrollAndPay(any(EnrollmentRequestDto.class));
    }

    @Test
    void enrollAndPay_whenInvalid_returns400() throws Exception {
        // Missing required fields , should fail @Valid
        String invalidJson = "{}";

        mockMvc.perform(post("/api/v1/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(enrollmentService);
    }
}
