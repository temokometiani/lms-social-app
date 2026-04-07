package com.example.lms.integration;

import com.example.lms.lesson.controller.LessonController;
import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.enums.LessonType;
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

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = LessonController.class)
@AutoConfigureMockMvc(addFilters = false)
class LessonControllerITest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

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
    void getById_whenInvalidUuid_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/lessons/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(lessonService);
    }

    @Test
    void getById_whenNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(lessonService.getById(id)).thenThrow(new EntityNotFoundException("Lesson not found :" + id));

        mockMvc.perform(get("/api/v1/lessons/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(lessonService).getById(id);
    }

    @Test
    void getAllByCourseId_returns200_andPage() throws Exception {
        UUID courseId = UUID.randomUUID();

        LessonResponseDto l1 = LessonResponseDto.builder().id(UUID.randomUUID()).title("L1").build();
        LessonResponseDto l2 = LessonResponseDto.builder().id(UUID.randomUUID()).title("L2").build();

        Pageable pageable = PageRequest.of(0, 5);
        Page<LessonResponseDto> page = new PageImpl<>(List.of(l1, l2), pageable, 2);

        when(lessonService.getAllByCourseId(eq(courseId), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/lessons/course/{courseId}", courseId)
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2));

        verify(lessonService).getAllByCourseId(eq(courseId), any(Pageable.class));
    }

    @Test
    void delete_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/lessons/{id}", id))
                .andExpect(status().isNoContent());

        verify(lessonService).deleteById(id);
    }

    @Test
    void update_returns200() throws Exception {
        UUID id = UUID.randomUUID();

        LessonRequestDto request = LessonRequestDto.builder()
                .type("VIDEO")
                .title("Updated")
                .duration(20)
                .url("new-url")
                .build();

        LessonResponseDto response = LessonResponseDto.builder()
                .id(id)
                .title("Updated")
                .type(LessonType.VIDEO)
                .url("new-url")
                .build();

        when(lessonService.updateById(eq(id), any(LessonRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/lessons/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.type").value("VIDEO"));

        verify(lessonService).updateById(eq(id), any(LessonRequestDto.class));
    }

    @Test
    void update_whenValidationFails_returns400() throws Exception {
        UUID id = UUID.randomUUID();

        String invalidJson = """
            { "type": "VIDEO" }
            """;

        mockMvc.perform(put("/api/v1/lessons/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(lessonService);
    }

    @Test
    void update_whenNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();

        LessonRequestDto request = LessonRequestDto.builder()
                .type("VIDEO")
                .title("Updated")
                .duration(20)
                .url("new-url")
                .build();

        when(lessonService.updateById(eq(id), any(LessonRequestDto.class)))
                .thenThrow(new EntityNotFoundException("Lesson not found :" + id));

        mockMvc.perform(put("/api/v1/lessons/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(lessonService).updateById(eq(id), any(LessonRequestDto.class));
    }
}