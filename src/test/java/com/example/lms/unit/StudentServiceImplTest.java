package com.example.lms.unit;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.mapper.StudentMapper;
import com.example.lms.student.model.Student;
import com.example.lms.student.repository.StudentRepository;
import com.example.lms.student.service.impl.StudentServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StudentServiceImplTest {

    private StudentRepository studentRepository;
    private StudentMapper studentMapper;
    private StudentServiceImpl service;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        studentMapper = mock(StudentMapper.class);
        service = new StudentServiceImpl(studentRepository, studentMapper);
    }

    @Test
    void getAll_returnsPageMappedDtos() {
        Pageable pageable = PageRequest.of(0, 2);

        Student s1 = Student.builder().id(UUID.randomUUID()).email("a@a.com").locale("en").build();
        Student s2 = Student.builder().id(UUID.randomUUID()).email("b@b.com").locale("ka").build();
        Page<Student> page = new PageImpl<>(List.of(s1, s2), pageable, 2);

        StudentResponseDto d1 = StudentResponseDto.builder().id(s1.getId()).email("a@a.com").locale("en").build();
        StudentResponseDto d2 = StudentResponseDto.builder().id(s2.getId()).email("b@b.com").locale("ka").build();

        when(studentRepository.findAll(pageable)).thenReturn(page);
        when(studentMapper.toDto(s1)).thenReturn(d1);
        when(studentMapper.toDto(s2)).thenReturn(d2);

        Page<StudentResponseDto> result = service.getAll(pageable);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).containsExactly(d1, d2);

        verify(studentRepository).findAll(pageable);
        verify(studentMapper).toDto(s1);
        verify(studentMapper).toDto(s2);
    }

    @Test
    void updateById_whenStudentNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(studentRepository.findById(id)).thenReturn(Optional.empty());

        StudentRequestDto req = StudentRequestDto.builder()
                .firstName("A")
                .lastName("B")
                .email("a@a.com")
                .coins(new BigDecimal("1.00"))
                .locale("en")
                .build();

        assertThatThrownBy(() -> service.updateById(id, req))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Student not found");

        verify(studentRepository).findById(id);
        verifyNoInteractions(studentMapper);
    }

    @Test
    void updateById_whenEmailChangesAndNewEmailExists_throws() {
        UUID id = UUID.randomUUID();

        Student entity = Student.builder()
                .id(id)
                .email("old@a.com")
                .locale("en")
                .build();

        StudentRequestDto req = StudentRequestDto.builder()
                .firstName("A")
                .lastName("B")
                .email("new@a.com")
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .coins(new BigDecimal("2.00"))
                .locale("ka")
                .build();

        when(studentRepository.findById(id)).thenReturn(Optional.of(entity));
        when(studentRepository.existsByEmail("new@a.com")).thenReturn(true);

        assertThatThrownBy(() -> service.updateById(id, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Student with email already exists: new@a.com");

        verify(studentRepository).findById(id);
        verify(studentRepository).existsByEmail("new@a.com");
        verifyNoInteractions(studentMapper);
    }

    @Test
    void updateById_whenEmailNotChanged_doesNotCheckExistsByEmail() {
        UUID id = UUID.randomUUID();

        Student entity = Student.builder()
                .id(id)
                .email("same@a.com")
                .locale("ka")
                .build();

        StudentRequestDto req = StudentRequestDto.builder()
                .firstName("A")
                .lastName("B")
                .email("same@a.com")
                .coins(new BigDecimal("2.00"))
                .locale("en")
                .build();

        when(studentRepository.findById(id)).thenReturn(Optional.of(entity));
        when(studentMapper.toDto(entity)).thenReturn(StudentResponseDto.builder().id(id).build());

        service.updateById(id, req);

        verify(studentRepository).findById(id);
        verify(studentRepository, never()).existsByEmail(anyString());
        verify(studentMapper).toDto(entity);
    }

    @Test
    void updateById_whenLocaleNull_defaultsToEn() {
        UUID id = UUID.randomUUID();

        Student entity = Student.builder()
                .id(id)
                .email("x@x.com")
                .locale("ka")
                .build();

        StudentRequestDto req = StudentRequestDto.builder()
                .firstName("A")
                .lastName("B")
                .email("x@x.com")
                .coins(new BigDecimal("2.00"))
                .locale(null)
                .build();

        when(studentRepository.findById(id)).thenReturn(Optional.of(entity));
        when(studentMapper.toDto(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            return StudentResponseDto.builder()
                    .id(s.getId())
                    .email(s.getEmail())
                    .locale(s.getLocale())
                    .build();
        });

        StudentResponseDto result = service.updateById(id, req);

        assertThat(entity.getLocale()).isEqualTo("en");
        assertThat(result.getLocale()).isEqualTo("en");
    }

    @Test
    void updateById_whenLocaleBlank_defaultsToEn() {
        UUID id = UUID.randomUUID();

        Student entity = Student.builder()
                .id(id)
                .email("x@x.com")
                .locale("ka")
                .build();

        StudentRequestDto req = StudentRequestDto.builder()
                .firstName("A")
                .lastName("B")
                .email("x@x.com")
                .coins(new BigDecimal("2.00"))
                .locale("   ")
                .build();

        when(studentRepository.findById(id)).thenReturn(Optional.of(entity));
        when(studentMapper.toDto(any(Student.class))).thenReturn(StudentResponseDto.builder().id(id).build());

        service.updateById(id, req);

        assertThat(entity.getLocale()).isEqualTo("en");
    }

    @Test
    void updateById_whenLocaleHasSpacesAndUppercase_normalizesToLowerTrimmed() {
        UUID id = UUID.randomUUID();

        Student entity = Student.builder()
                .id(id)
                .email("x@x.com")
                .locale("en")
                .build();

        StudentRequestDto req = StudentRequestDto.builder()
                .firstName("A")
                .lastName("B")
                .email("x@x.com")
                .coins(new BigDecimal("2.00"))
                .locale("  KA  ")
                .build();

        when(studentRepository.findById(id)).thenReturn(Optional.of(entity));
        when(studentMapper.toDto(any(Student.class))).thenReturn(StudentResponseDto.builder().id(id).build());

        service.updateById(id, req);

        assertThat(entity.getLocale()).isEqualTo("ka");
    }
}
