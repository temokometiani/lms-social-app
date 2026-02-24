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
import org.mockito.Answers;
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

        studentMapper = mock(StudentMapper.class, Answers.CALLS_REAL_METHODS);

        service = new StudentServiceImpl(studentRepository, studentMapper);

        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        when(studentMapper.toDto(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            return StudentResponseDto.builder()
                    .id(s.getId())
                    .email(s.getEmail())
                    .locale(s.getLocale())
                    .build();
        });
    }

    @Test
    void create_success_savesAndMaps() {
        StudentRequestDto req = StudentRequestDto.builder()
                .firstName("John")
                .lastName("wick")
                .email("john@.com")
                .dateOfBirth(LocalDate.now())
                .coins(new BigDecimal("5.00"))
                .locale("en")
                .build();

        when(studentRepository.existsByEmail("john@.com")).thenReturn(false);

        when(studentMapper.toEntity(req)).thenReturn(
                Student.builder()
                        .id(UUID.randomUUID())
                        .email("john@.com")
                        .locale("en")
                        .build()
        );

        StudentResponseDto result = service.create(req);

        verify(studentRepository).existsByEmail("john@.com");
        verify(studentMapper).toEntity(req);
        verify(studentRepository).save(any(Student.class));
        verify(studentMapper).toDto(any(Student.class));

        assertThat(result.getEmail()).isEqualTo("john@.com");
    }

    @Test
    void create_duplicateEmail_throws() {
        StudentRequestDto req = StudentRequestDto.builder()
                .email("dup@dup.com")
                .build();

        when(studentRepository.existsByEmail("dup@dup.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Student with email already exists");

        verify(studentRepository).existsByEmail("dup@dup.com");
        verify(studentRepository, never()).save(any());
        verify(studentMapper, never()).toEntity(any());
    }

    @Test
    void getAll_returnsPageMappedDtos() {
        Pageable pageable = PageRequest.of(0, 2);

        Student s1 = Student.builder().id(UUID.randomUUID()).email("a@a.com").locale("en").build();
        Student s2 = Student.builder().id(UUID.randomUUID()).email("b@b.com").locale("ka").build();

        Page<Student> page = new PageImpl<>(List.of(s1, s2), pageable, 2);
        when(studentRepository.findAll(pageable)).thenReturn(page);

        Page<StudentResponseDto> result = service.getAll(pageable);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).extracting(StudentResponseDto::getEmail)
                .containsExactly("a@a.com", "b@b.com");

        verify(studentRepository).findAll(pageable);
        verify(studentMapper).toDto(s1);
        verify(studentMapper).toDto(s2);
    }

    @Test
    void getById_success_returnsDto() {
        UUID id = UUID.randomUUID();
        Student entity = Student.builder()
                .id(id)
                .email("a@a.com")
                .locale("en")
                .build();

        when(studentRepository.findById(id)).thenReturn(Optional.of(entity));

        StudentResponseDto result = service.getById(id);

        verify(studentRepository).findById(id);
        verify(studentMapper).toDto(entity);

        assertThat(result.getEmail()).isEqualTo("a@a.com");
    }

    @Test
    void getById_missing_throws() {
        UUID id = UUID.randomUUID();
        when(studentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Student not found");

        verify(studentRepository).findById(id);
        verify(studentMapper, never()).toDto(any());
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
        verify(studentRepository, never()).existsByEmail(anyString());
        verify(studentRepository, never()).save(any(Student.class));
        verify(studentMapper, never()).toDto(any(Student.class));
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

        service.updateById(id, req);

        verify(studentRepository).findById(id);
        verify(studentRepository, never()).existsByEmail(anyString());
        verify(studentRepository).save(entity);

        // new behavior: locale normalization delegated to mapper
        verify(studentMapper).mapLocale("en");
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

        StudentResponseDto result = service.updateById(id, req);

        assertThat(entity.getLocale()).isEqualTo("en");
        assertThat(result.getLocale()).isEqualTo("en");

        verify(studentMapper).mapLocale(null);
        verify(studentRepository).save(entity);
        verify(studentMapper).toDto(entity);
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

        StudentResponseDto result = service.updateById(id, req);

        assertThat(entity.getLocale()).isEqualTo("en");
        assertThat(result.getLocale()).isEqualTo("en");

        verify(studentMapper).mapLocale("   ");
        verify(studentRepository).save(entity);
        verify(studentMapper).toDto(entity);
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

        StudentResponseDto result = service.updateById(id, req);

        assertThat(entity.getLocale()).isEqualTo("ka");
        assertThat(result.getLocale()).isEqualTo("ka");

        verify(studentMapper).mapLocale("  KA  ");
        verify(studentRepository).save(entity);
        verify(studentMapper).toDto(entity);
    }
}