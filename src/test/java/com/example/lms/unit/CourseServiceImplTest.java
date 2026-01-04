package com.example.lms.unit;
import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.mapper.CourseMapper;
import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.course.service.impl.CourseServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CourseServiceImpl
 * Focus:
 *  CRUD behavior
 *  field updates in update()
 *  correct exceptions on missing entities
 */
class CourseServiceImplTest {

    private CourseRepository courseRepository;
    private CourseMapper courseMapper;

    private CourseServiceImpl service;

    @BeforeEach
    void setUp() {
        courseRepository = mock(CourseRepository.class);
        courseMapper = mock(CourseMapper.class);
        service = new CourseServiceImpl(courseRepository, courseMapper);
    }

    /**
     * create():
     *  maps request to entity
     * saves
     * maps saved to dto
     */
    @Test
    void create_savesAndReturnsDto() {
        CourseRequestDto req = CourseRequestDto.builder()
                .title("Java")
                .description("Basics")
                .price(new BigDecimal("10.00"))
                .coinsPaid(new BigDecimal("0.00"))
                .build();

        Course entity = Course.builder().title("Java").build();
        Course saved = Course.builder().id(UUID.randomUUID()).title("Java").build();
        CourseResponseDto dto = CourseResponseDto.builder().id(saved.getId()).title("Java").build();

        when(courseMapper.toEntity(req)).thenReturn(entity);
        when(courseRepository.save(entity)).thenReturn(saved);
        when(courseMapper.toResponseDto(saved)).thenReturn(dto);

        CourseResponseDto result = service.create(req);

        assertThat(result.getId()).isEqualTo(saved.getId());
        assertThat(result.getTitle()).isEqualTo("Java");

        verify(courseRepository).save(entity);
        verify(courseMapper).toEntity(req);
        verify(courseMapper).toResponseDto(saved);
    }

    /**
     * getById():
     *  exists and  returns mapped dto
     */
    @Test
    void getById_whenExists_returnsDto() {
        UUID id = UUID.randomUUID();
        Course entity = Course.builder().id(id).title("DPT").build();
        CourseResponseDto dto = CourseResponseDto.builder().id(id).title("DPT").build();

        when(courseRepository.findById(id)).thenReturn(Optional.of(entity));
        when(courseMapper.toResponseDto(entity)).thenReturn(dto);

        CourseResponseDto result = service.getById(id);

        assertThat(result.getTitle()).isEqualTo("DPT");
        verify(courseRepository).findById(id);
        verify(courseMapper).toResponseDto(entity);
    }

    /**
     * getById():
     *  missing and EntityNotFoundException
     */
    @Test
    void getById_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(courseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseMapper, never()).toResponseDto(any());
    }

    /**
     * getAll():
     *  maps list to dto list
     */
    @Test
    void getAll_returnsMappedDtos() {
        Course c1 = Course.builder().id(UUID.randomUUID()).title("A").build();
        Course c2 = Course.builder().id(UUID.randomUUID()).title("B").build();

        when(courseRepository.findAll()).thenReturn(List.of(c1, c2));
        when(courseMapper.toResponseDto(c1)).thenReturn(CourseResponseDto.builder().id(c1.getId()).title("A").build());
        when(courseMapper.toResponseDto(c2)).thenReturn(CourseResponseDto.builder().id(c2.getId()).title("B").build());

        List<CourseResponseDto> result = service.getAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CourseResponseDto::getTitle).containsExactly("A", "B");
    }

    /**
     * update():
     *  entity exists,service updates fields using setters,returns mapped dto
     */
    @Test
    void update_whenExists_updatesFieldsAndReturnsDto() {
        UUID id = UUID.randomUUID();

        Course existing = Course.builder()
                .id(id)
                .title("Old")
                .description("OldDesc")
                .price(new BigDecimal("1.00"))
                .coinsPaid(new BigDecimal("2.00"))
                .build();

        CourseRequestDto req = CourseRequestDto.builder()
                .title("New")
                .description("NewDesc")
                .price(new BigDecimal("10.00"))
                .coinsPaid(new BigDecimal("20.00"))
                .build();

        when(courseRepository.findById(id)).thenReturn(Optional.of(existing));

        CourseResponseDto dto = CourseResponseDto.builder()
                .id(id)
                .title("New")
                .description("NewDesc")
                .price(new BigDecimal("10.00"))
                .coinsPaid(new BigDecimal("20.00"))
                .build();

        when(courseMapper.toResponseDto(existing)).thenReturn(dto);

        CourseResponseDto result = service.update(id, req);

        // Assert entity changed
        assertThat(existing.getTitle()).isEqualTo("New");
        assertThat(existing.getDescription()).isEqualTo("NewDesc");
        assertThat(existing.getPrice()).isEqualByComparingTo("10.00");
        assertThat(existing.getCoinsPaid()).isEqualByComparingTo("20.00");

        // Assert returned dto
        assertThat(result.getTitle()).isEqualTo("New");
        assertThat(result.getCoinsPaid()).isEqualByComparingTo("20.00");
    }

    /**
     * update():
     *  missing , EntityNotFoundException
     */
    @Test
    void update_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(courseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, CourseRequestDto.builder().build()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseMapper, never()).toResponseDto(any());
    }

    /**
     * delete():
     *  exists and deleteById called
     */
    @Test
    void delete_whenExists_deletes() {
        UUID id = UUID.randomUUID();
        when(courseRepository.existsById(id)).thenReturn(true);

        service.delete(id);

        verify(courseRepository).deleteById(id);
    }

    /**
     * delete():
     *  missing , EntityNotFoundException
     */
    @Test
    void delete_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(courseRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository, never()).deleteById(any());
    }
}
