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
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for StudentServiceImpl
 * Repository + mapper mocked
 *  assert business rules and verify repository interactions
 */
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

    /**
     * create():
     * if email is unique
     * mapper converts request to entity
     * repository saves
     * mapper converts saved to response
     */
    @Test
    void create_whenEmailUnique_savesAndReturnsDto() {
        StudentRequestDto req = StudentRequestDto.builder()
                .firstName("T")
                .lastName("K")
                .email("t@example.com")
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .coins(new BigDecimal("10.00"))
                .build();

        Student entity = Student.builder()
                .firstName("T")
                .lastName("K")
                .email("t@example.com")
                .coins(new BigDecimal("10.00"))
                .build();

        Student saved = Student.builder()
                .id(UUID.randomUUID())
                .firstName("T")
                .lastName("K")
                .email("t@example.com")
                .coins(new BigDecimal("10.00"))
                .build();

        StudentResponseDto dto = StudentResponseDto.builder()
                .id(saved.getId())
                .firstName("T")
                .lastName("K")
                .email("t@example.com")
                .coins(new BigDecimal("10.00"))
                .build();

        when(studentRepository.existsByEmail("t@example.com")).thenReturn(false);
        when(studentMapper.toEntity(req)).thenReturn(entity);
        when(studentRepository.save(entity)).thenReturn(saved);
        when(studentMapper.toResponseDto(saved)).thenReturn(dto);

        StudentResponseDto result = service.create(req);

        assertThat(result.getId()).isEqualTo(saved.getId());
        assertThat(result.getEmail()).isEqualTo("t@example.com");

        verify(studentRepository).existsByEmail("t@example.com");
        verify(studentRepository).save(entity);
        verify(studentMapper).toEntity(req);
        verify(studentMapper).toResponseDto(saved);
    }

    /**
     * create():
     *  if email already exists , IllegalArgumentException
     *  must not call save()
     */
    @Test
    void create_whenEmailExists_throws_andDoesNotSave() {
        StudentRequestDto req = StudentRequestDto.builder()
                .email("dup@example.com")
                .build();

        when(studentRepository.existsByEmail("dup@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");

        verify(studentRepository).existsByEmail("dup@example.com");
        verify(studentRepository, never()).save(any());
        verifyNoInteractions(studentMapper);
    }

    /**
     * getById():
     * when student exists returns mapped dto
     */
    @Test
    void getById_whenExists_returnsDto() {
        UUID id = UUID.randomUUID();

        Student entity = Student.builder()
                .id(id)
                .email("a@a.com")
                .build();

        StudentResponseDto dto = StudentResponseDto.builder()
                .id(id)
                .email("a@a.com")
                .build();

        when(studentRepository.findById(id)).thenReturn(Optional.of(entity));
        when(studentMapper.toResponseDto(entity)).thenReturn(dto);

        StudentResponseDto result = service.getById(id);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getEmail()).isEqualTo("a@a.com");

        verify(studentRepository).findById(id);
        verify(studentMapper).toResponseDto(entity);
    }

    /**
     * getById():
     *  when missing , EntityNotFoundException
     */
    @Test
    void getById_whenMissing_throwsEntityNotFound() {
        UUID id = UUID.randomUUID();
        when(studentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Student not found");

        verify(studentMapper, never()).toResponseDto(any());
    }

    /**
     * getAll():
     * should map each entity to dto
     */
    @Test
    void getAll_returnsMappedDtos() {
        Student s1 = Student.builder().id(UUID.randomUUID()).email("a@a.com").build();
        Student s2 = Student.builder().id(UUID.randomUUID()).email("b@b.com").build();

        when(studentRepository.findAll()).thenReturn(List.of(s1, s2));
        when(studentMapper.toResponseDto(s1)).thenReturn(StudentResponseDto.builder().id(s1.getId()).email("a@a.com").build());
        when(studentMapper.toResponseDto(s2)).thenReturn(StudentResponseDto.builder().id(s2.getId()).email("b@b.com").build());

        List<StudentResponseDto> result = service.getAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(StudentResponseDto::getEmail)
                .containsExactly("a@a.com", "b@b.com");

        verify(studentRepository).findAll();
        verify(studentMapper).toResponseDto(s1);
        verify(studentMapper).toResponseDto(s2);
    }

    /**
     * update():
     *  student exists
     *  email not changed,  should not check existsByEmail
     *  updates fields on entity
     *  returns mapped dto
     */
    @Test
    void update_whenExists_andEmailUnchanged_updatesFieldsAndReturnsDto() {
        UUID id = UUID.randomUUID();

        Student existing = Student.builder()
                .id(id)
                .firstName("Old")
                .lastName("Name")
                .email("same@example.com")
                .coins(new BigDecimal("1.00"))
                .build();

        StudentRequestDto req = StudentRequestDto.builder()
                .firstName("New")
                .lastName("Surname")
                .email("same@example.com") // unchanged
                .dateOfBirth(LocalDate.of(1999, 5, 5))
                .coins(new BigDecimal("99.00"))
                .build();

        when(studentRepository.findById(id)).thenReturn(Optional.of(existing));

        // mapper output dto should reflect updated entity (we mock it)
        StudentResponseDto dto = StudentResponseDto.builder()
                .id(id)
                .firstName("New")
                .lastName("Surname")
                .email("same@example.com")
                .coins(new BigDecimal("99.00"))
                .build();

        when(studentMapper.toResponseDto(existing)).thenReturn(dto);

        StudentResponseDto result = service.update(id, req);

        // Assert entity changed (service does direct setters)
        assertThat(existing.getFirstName()).isEqualTo("New");
        assertThat(existing.getLastName()).isEqualTo("Surname");
        assertThat(existing.getCoins()).isEqualByComparingTo("99.00");

        // Assert returned dto
        assertThat(result.getFirstName()).isEqualTo("New");
        assertThat(result.getCoins()).isEqualByComparingTo("99.00");

        //  because email unchanged, service must NOT check existsByEmail(newEmail)
        verify(studentRepository).findById(id);
        verify(studentRepository, never()).existsByEmail(anyString());
        verify(studentMapper).toResponseDto(existing);
    }

    /**
     * update():
     * student exists
     * email changes
     * but new email already exists , IllegalArgumentException
     */
    @Test
    void update_whenEmailChangesToExistingEmail_throws() {
        UUID id = UUID.randomUUID();

        Student existing = Student.builder()
                .id(id)
                .email("old@example.com")
                .build();

        StudentRequestDto req = StudentRequestDto.builder()
                .email("new@example.com")
                .build();

        when(studentRepository.findById(id)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByEmail("new@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.update(id, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");

        verify(studentRepository).findById(id);
        verify(studentRepository).existsByEmail("new@example.com");
        verify(studentMapper, never()).toResponseDto(any());
    }

    /**
     * delete():
     * exists , deleteById called
     */
    @Test
    void delete_whenExists_deletes() {
        UUID id = UUID.randomUUID();
        when(studentRepository.existsById(id)).thenReturn(true);

        service.delete(id);

        verify(studentRepository).deleteById(id);
    }

    /**
     * delete():
     * missing , EntityNotFoundException
     * must NOT call deleteById
     */
    @Test
    void delete_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(studentRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Student not found");

        verify(studentRepository, never()).deleteById(any());
    }
}
