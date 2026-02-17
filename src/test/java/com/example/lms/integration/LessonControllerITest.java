package com.example.lms.integration;

import com.example.lms.lesson.controller.LessonController;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.service.LessonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
}
