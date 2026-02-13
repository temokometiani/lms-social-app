package com.example.lms.integration;

import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.service.CourseService;
import com.example.lms.lesson.service.LessonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for CourseController (MVC slice).
 *
 * What this tests:
 *  URL mappings
 *  request/response JSON serialization
 *  validation (@Valid) → 400 for invalid requests
 *  correct status codes
 *  controller calls service methods
 */
@WebMvcTest(controllers = com.example.lms.course.controller.CourseController.class)
@AutoConfigureMockMvc(addFilters = false)
class CourseControllerITest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    CourseService courseService;

    @MockBean
    LessonService lessonService;

    @Test
    void create_returns201_andBody() throws Exception {
        // request JSON
        CourseRequestDto request = CourseRequestDto.builder()
                .title("Java")
                .description("Basics")
                .price(new BigDecimal("10.00"))
                .coinsPaid(new BigDecimal("0.00"))
                .build();

        UUID id = UUID.randomUUID();
        CourseResponseDto response = CourseResponseDto.builder()
                .id(id)
                .title("Java")
                .description("Basics")
                .price(new BigDecimal("10.00"))
                .coinsPaid(new BigDecimal("0.00"))
                .build();

        when(courseService.create(any(CourseRequestDto.class))).thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/v1/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Java"));

        verify(courseService, times(1)).create(any(CourseRequestDto.class));
    }

    @Test
    void create_whenInvalid_returns400() throws Exception {
        //  invalid request (example: missing required title)
        // If  DTO rules differ, adjust fields to violate @Valid constraints.
        CourseRequestDto invalidRequest = CourseRequestDto.builder()
                .title(null)
                .build();

        // Act + Assert
        mockMvc.perform(post("/api/v1/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        // Service should NOT be called if validation fails
        verifyNoInteractions(courseService);
    }

    @Test
    void getById_returns200() throws Exception {
        UUID id = UUID.randomUUID();

        CourseResponseDto response = CourseResponseDto.builder()
                .id(id)
                .title("DPT")
                .build();

        when(courseService.getById(id)).thenReturn(response);

        mockMvc.perform(get("/api/v1/courses/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("DPT"));

        verify(courseService).getById(id);
    }

    @Test
    void getAll_returns200_andList() throws Exception {
        CourseResponseDto c1 = CourseResponseDto.builder().id(UUID.randomUUID()).title("A").build();
        CourseResponseDto c2 = CourseResponseDto.builder().id(UUID.randomUUID()).title("B").build();

        when(courseService.getAll()).thenReturn(List.of(c1, c2));

        mockMvc.perform(get("/api/v1/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("A"))
                .andExpect(jsonPath("$[1].title").value("B"));

        verify(courseService).getAll();
    }

    @Test
    void update_returns200() throws Exception {
        UUID id = UUID.randomUUID();

        CourseRequestDto request = CourseRequestDto.builder()
                .title("Updated")
                .description("NewDesc")
                .price(new BigDecimal("99.00"))
                .coinsPaid(new BigDecimal("1.00"))
                .build();

        CourseResponseDto response = CourseResponseDto.builder()
                .id(id)
                .title("Updated")
                .description("NewDesc")
                .price(new BigDecimal("99.00"))
                .coinsPaid(new BigDecimal("1.00"))
                .build();

        when(courseService.updateById(eq(id), any(CourseRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/courses/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Updated"));

        verify(courseService).updateById(eq(id), any(CourseRequestDto.class));
    }

    @Test
    void delete_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/courses/{id}", id))
                .andExpect(status().isNoContent());

        verify(courseService).deleteById(id);
    }
}
