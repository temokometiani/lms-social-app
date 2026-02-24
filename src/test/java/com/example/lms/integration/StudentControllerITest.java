package com.example.lms.integration;

import com.example.lms.student.controller.StudentController;
import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.service.StudentService;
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
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = StudentController.class)
@AutoConfigureMockMvc(addFilters = false)
class StudentControllerITest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean StudentService studentService;

    @Test
    void create_withoutLocale_defaultsToEn_returns201() throws Exception {
        StudentRequestDto request = StudentRequestDto.builder()
                .firstName("Teimuraz")
                .lastName("Kometiani")
                .email("t@example.com")
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .coins(new BigDecimal("10.00"))
                .build();

        UUID id = UUID.randomUUID();
        StudentResponseDto response = StudentResponseDto.builder()
                .id(id)
                .firstName("Teimuraz")
                .lastName("Kometiani")
                .email("t@example.com")
                .coins(new BigDecimal("10.00"))
                .locale("en")
                .build();

        when(studentService.create(any(StudentRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("t@example.com"))
                .andExpect(jsonPath("$.locale").value("en"));

        verify(studentService).create(any(StudentRequestDto.class));
    }

    @Test
    void create_whenDuplicateEmail_returns400() throws Exception {
        StudentRequestDto request = StudentRequestDto.builder()
                .firstName("A")
                .lastName("B")
                .email("dup@example.com")
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .coins(new BigDecimal("10.00"))
                .build();

        when(studentService.create(any(StudentRequestDto.class)))
                .thenThrow(new IllegalArgumentException("Student with email already exists :dup@example.com"));

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(studentService).create(any(StudentRequestDto.class));
    }

    @Test
    void getById_returns200() throws Exception {
        UUID id = UUID.randomUUID();

        StudentResponseDto response = StudentResponseDto.builder()
                .id(id)
                .email("a@a.com")
                .locale("en")
                .build();

        when(studentService.getById(id)).thenReturn(response);

        mockMvc.perform(get("/api/v1/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("a@a.com"))
                .andExpect(jsonPath("$.locale").value("en"));

        verify(studentService).getById(id);
    }

    @Test
    void getById_whenInvalidUuid_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/students/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(studentService);
    }

    @Test
    void getById_whenNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(studentService.getById(id)).thenThrow(new EntityNotFoundException("Student not found :" + id));

        mockMvc.perform(get("/api/v1/students/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(studentService).getById(id);
    }

    @Test
    void getAll_returns200_andPage() throws Exception {
        StudentResponseDto s1 = StudentResponseDto.builder().id(UUID.randomUUID()).email("a@a.com").locale("en").build();
        StudentResponseDto s2 = StudentResponseDto.builder().id(UUID.randomUUID()).email("b@b.com").locale("ka").build();

        Pageable pageable = PageRequest.of(0, 10, Sort.by("email").ascending());
        Page<StudentResponseDto> page = new PageImpl<>(List.of(s1, s2), pageable, 2);

        when(studentService.getAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/students")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "email,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2));

        verify(studentService).getAll(any(Pageable.class));
    }

    @Test
    void update_returns200() throws Exception {
        UUID id = UUID.randomUUID();

        StudentRequestDto request = StudentRequestDto.builder()
                .firstName("New")
                .lastName("Name")
                .email("new@example.com")
                .dateOfBirth(LocalDate.of(2001, 2, 2))
                .coins(new BigDecimal("99.00"))
                .build();

        StudentResponseDto response = StudentResponseDto.builder()
                .id(id)
                .firstName("New")
                .lastName("Name")
                .email("new@example.com")
                .coins(new BigDecimal("99.00"))
                .locale("en")
                .build();

        when(studentService.updateById(eq(id), any(StudentRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@example.com"))
                .andExpect(jsonPath("$.locale").value("en"));

        verify(studentService).updateById(eq(id), any(StudentRequestDto.class));
    }

    @Test
    void delete_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/students/{id}", id))
                .andExpect(status().isNoContent());

        verify(studentService).deleteById(id);
    }
}