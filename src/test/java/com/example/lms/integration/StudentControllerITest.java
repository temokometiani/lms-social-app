package com.example.lms.integration;

import com.example.lms.student.controller.StudentController;
import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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
                // locale is intentionally missing
                .build();

        UUID id = UUID.randomUUID();

        StudentResponseDto response = StudentResponseDto.builder()
                .id(id)
                .firstName("Teimuraz")
                .lastName("Kometiani")
                .email("t@example.com")
                .coins(new BigDecimal("10.00"))
                .locale("en") // expected after defaulting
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
    void create_withInvalidLocale_returns400() throws Exception {
        // locale is present but invalid
        String invalidJson = """
            {
              "firstName": "A",
              "lastName": "B",
              "email": "a@b.com",
              "dateOfBirth": "2000-01-01",
              "coins": 10.00,
              "locale": "de"
            }
            """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(studentService);
    }

    @Test
    void create_whenMissingRequiredFields_returns400() throws Exception {
        String invalidJson = """
            { "firstName": "", "lastName": "", "email": "" }
            """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(studentService);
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
    void getAll_returns200_andList() throws Exception {
        StudentResponseDto s1 = StudentResponseDto.builder().id(UUID.randomUUID()).email("a@a.com").locale("en").build();
        StudentResponseDto s2 = StudentResponseDto.builder().id(UUID.randomUUID()).email("b@b.com").locale("ka").build();

        when(studentService.getAll()).thenReturn(List.of(s1, s2));

        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(studentService).getAll();
    }

    @Test
    void update_withoutLocale_returns200() throws Exception {
        UUID id = UUID.randomUUID();

        StudentRequestDto request = StudentRequestDto.builder()
                .firstName("New")
                .lastName("Name")
                .email("new@example.com")
                .dateOfBirth(LocalDate.of(2001, 2, 2))
                .coins(new BigDecimal("99.00"))
                // locale missing on purpose
                .build();

        StudentResponseDto response = StudentResponseDto.builder()
                .id(id)
                .firstName("New")
                .lastName("Name")
                .email("new@example.com")
                .coins(new BigDecimal("99.00"))
                .locale("en") // depends on your update behavior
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
    void update_withInvalidLocale_returns400() throws Exception {
        UUID id = UUID.randomUUID();

        String invalidJson = """
            {
              "firstName": "New",
              "lastName": "Name",
              "email": "new@example.com",
              "dateOfBirth": "2001-02-02",
              "coins": 99.00,
              "locale": "ru"
            }
            """;

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(studentService);
    }

    @Test
    void delete_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/students/{id}", id))
                .andExpect(status().isNoContent());

        verify(studentService).deleteById(id);
    }
}
