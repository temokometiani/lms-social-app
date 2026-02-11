package com.example.lms.unit;

import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.mapper.CourseMapper;
import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.course.repository.CourseSettingsRepository;
import com.example.lms.course.service.impl.CourseServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private CourseSettingsRepository courseSettingsRepository;

    @InjectMocks
    private CourseServiceImpl service;

    @Test
    void create_mapsSavesAndReturnsDto() {
        CourseRequestDto req = CourseRequestDto.builder()
                .title("Java")
                .description("Basics")
                .price(new BigDecimal("10.00"))
                .coinsPaid(BigDecimal.ZERO)
                .build();

        Course entity = new Course();
        Course saved = Course.builder().id(UUID.randomUUID()).title("Java").build();
        CourseResponseDto dto = CourseResponseDto.builder().id(saved.getId()).title("Java").build();

        when(courseMapper.toEntity(req)).thenReturn(entity);
        when(courseRepository.save(entity)).thenReturn(saved);
        when(courseMapper.toDto(saved)).thenReturn(dto);

        CourseResponseDto result = service.create(req);

        assertThat(result).isEqualTo(dto);

        verify(courseMapper).toEntity(req);
        verify(courseRepository).save(entity);
        verify(courseMapper).toDto(saved);
        verifyNoMoreInteractions(courseRepository, courseMapper, courseSettingsRepository);
    }

    @Test
    void getById_whenExists_returnsDto() {
        UUID id = UUID.randomUUID();
        Course entity = Course.builder().id(id).title("DPT").build();
        CourseResponseDto dto = CourseResponseDto.builder().id(id).title("DPT").build();

        when(courseRepository.findById(id)).thenReturn(Optional.of(entity));
        when(courseMapper.toDto(entity)).thenReturn(dto);

        CourseResponseDto result = service.getById(id);

        assertThat(result).isEqualTo(dto);

        verify(courseRepository).findById(id);
        verify(courseMapper).toDto(entity);
        verifyNoMoreInteractions(courseRepository, courseMapper, courseSettingsRepository);
    }

    @Test
    void getById_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(courseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).findById(id);
        verifyNoMoreInteractions(courseRepository, courseSettingsRepository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void getAll_returnsDtos() {
        List<Course> entities = List.of(
                Course.builder().id(UUID.randomUUID()).build(),
                Course.builder().id(UUID.randomUUID()).build()
        );

        List<CourseResponseDto> dtos = List.of(
                CourseResponseDto.builder().id(entities.get(0).getId()).build(),
                CourseResponseDto.builder().id(entities.get(1).getId()).build()
        );

        when(courseRepository.findAll()).thenReturn(entities);
        when(courseMapper.toDtos(entities)).thenReturn(dtos);

        List<CourseResponseDto> result = service.getAll();

        assertThat(result).isEqualTo(dtos);

        verify(courseRepository).findAll();
        verify(courseMapper).toDtos(entities);
        verifyNoMoreInteractions(courseRepository, courseMapper, courseSettingsRepository);
    }

    @Test
    void update_whenExists_updatesUsingMapper_saves_andReturnsDto() {
        UUID id = UUID.randomUUID();

        Course existing = Course.builder().id(id).title("Old").build();
        CourseRequestDto req = CourseRequestDto.builder().title("New").build();

        Course saved = Course.builder().id(id).title("New").build();
        CourseResponseDto dto = CourseResponseDto.builder().id(id).title("New").build();

        when(courseRepository.findById(id)).thenReturn(Optional.of(existing));
        when(courseRepository.save(existing)).thenReturn(saved);
        when(courseMapper.toDto(saved)).thenReturn(dto);

        doNothing().when(courseMapper).updateEntity(existing, req);

        CourseResponseDto result = service.updateById(id, req);

        assertThat(result).isEqualTo(dto);

        verify(courseRepository).findById(id);
        verify(courseMapper).updateEntity(existing, req);
        verify(courseRepository).save(existing);
        verify(courseMapper).toDto(saved);

        verifyNoMoreInteractions(courseRepository, courseMapper, courseSettingsRepository);
    }

    @Test
    void update_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(courseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateById(id, CourseRequestDto.builder().build()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).findById(id);
        verifyNoMoreInteractions(courseRepository, courseSettingsRepository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void delete_whenExists_deletes() {
        UUID id = UUID.randomUUID();
        when(courseRepository.existsById(id)).thenReturn(true);

        service.deleteById(id);

        verify(courseRepository).existsById(id);
        verify(courseRepository).deleteById(id);
        verifyNoMoreInteractions(courseRepository, courseSettingsRepository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void delete_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(courseRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).existsById(id);
        verifyNoMoreInteractions(courseRepository, courseSettingsRepository);
        verifyNoInteractions(courseMapper);
    }
}
