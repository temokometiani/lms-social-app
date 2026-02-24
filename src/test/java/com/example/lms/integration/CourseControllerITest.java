package com.example.lms.integration;

import com.example.lms.course.controller.CourseController;
import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.service.CourseService;
import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.service.LessonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CourseController.class)
@AutoConfigureMockMvc(addFilters = false)
class CourseControllerITest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean CourseService courseService;
    @MockBean LessonService lessonService;

    @Test
    void create_returns201_andBody() throws Exception {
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

        mockMvc.perform(post("/api/v1/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Java"));

        verify(courseService).create(any(CourseRequestDto.class));
    }

    @Test
    void create_whenInvalid_returns400() throws Exception {
        CourseRequestDto invalidRequest = CourseRequestDto.builder()
                .title(null)
                .build();

        mockMvc.perform(post("/api/v1/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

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
    void getById_whenInvalidUuid_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/courses/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(courseService);
    }

    @Test
    void getById_whenNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(courseService.getById(id)).thenThrow(new EntityNotFoundException("Course not found :" + id));

        mockMvc.perform(get("/api/v1/courses/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(courseService).getById(id);
    }

    @Test
    void getAll_returns200_andPage() throws Exception {
        CourseResponseDto c1 = CourseResponseDto.builder().id(UUID.randomUUID()).title("A").build();
        CourseResponseDto c2 = CourseResponseDto.builder().id(UUID.randomUUID()).title("B").build();

        Pageable pageable = PageRequest.of(0, 20, Sort.by("title").ascending());
        Page<CourseResponseDto> page = new PageImpl<>(List.of(c1, c2), pageable, 2);

        when(courseService.getAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/courses")
                        .param("page", "0")
                        .param("size", "20")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("A"))
                .andExpect(jsonPath("$.content[1].title").value("B"))
                .andExpect(jsonPath("$.totalElements").value(2));

        verify(courseService).getAll(any(Pageable.class));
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

    @Test
    void createLesson_returns201() throws Exception {
        UUID courseId = UUID.randomUUID();

        LessonRequestDto request = LessonRequestDto.builder()
                .type("VIDEO")
                .title("Intro")
                .duration(10)
                .url("https://example.com")
                .build();

        LessonResponseDto response = LessonResponseDto.builder()
                .id(UUID.randomUUID())
                .title("Intro")
                .type(com.example.lms.lesson.enums.LessonType.VIDEO)
                .url("https://example.com")
                .courseId(courseId)
                .build();

        when(lessonService.create(eq(courseId), any(LessonRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/courses/{courseId}/lessons", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Intro"))
                .andExpect(jsonPath("$.type").value("VIDEO"));

        verify(lessonService).create(eq(courseId), any(LessonRequestDto.class));
    }

    @Test
    void createLesson_whenCourseNotFound_returns404() throws Exception {
        UUID courseId = UUID.randomUUID();

        LessonRequestDto request = LessonRequestDto.builder()
                .type("VIDEO")
                .title("Intro")
                .duration(10)
                .url("https://example.com")
                .build();

        when(lessonService.create(eq(courseId), any(LessonRequestDto.class)))
                .thenThrow(new EntityNotFoundException("Course not found :" + courseId));

        mockMvc.perform(post("/api/v1/courses/{courseId}/lessons", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(lessonService).create(eq(courseId), any(LessonRequestDto.class));
    }
}