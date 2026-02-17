package com.example.lms.unit;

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
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock private CourseRepository courseRepository;
    @Mock private CourseMapper courseMapper;
    @Mock private CourseSettingsRepository courseSettingsRepository;

    @InjectMocks private CourseServiceImpl service;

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
        verifyNoInteractions(courseSettingsRepository);
    }

    @Test
    void getById_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(courseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).findById(id);
        verifyNoInteractions(courseMapper, courseSettingsRepository);
    }

    @Test
    void getAll_returnsPageOfDtos() {
        Pageable pageable = PageRequest.of(0, 2);

        Course e1 = Course.builder().id(UUID.randomUUID()).title("A").build();
        Course e2 = Course.builder().id(UUID.randomUUID()).title("B").build();
        Page<Course> entities = new PageImpl<>(List.of(e1, e2), pageable, 2);

        CourseResponseDto d1 = CourseResponseDto.builder().id(e1.getId()).title("A").build();
        CourseResponseDto d2 = CourseResponseDto.builder().id(e2.getId()).title("B").build();

        when(courseRepository.findAll(pageable)).thenReturn(entities);
        when(courseMapper.toDto(e1)).thenReturn(d1);
        when(courseMapper.toDto(e2)).thenReturn(d2);

        Page<CourseResponseDto> result = service.getAll(pageable);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).containsExactly(d1, d2);

        verify(courseRepository).findAll(pageable);
        verify(courseMapper).toDto(e1);
        verify(courseMapper).toDto(e2);
        verifyNoInteractions(courseSettingsRepository);
    }

    @Test
    void update_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(courseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateById(id, com.example.lms.course.dto.request.CourseRequestDto.builder().build()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).findById(id);
        verifyNoInteractions(courseMapper, courseSettingsRepository);
    }

    @Test
    void delete_whenExists_deletes() {
        UUID id = UUID.randomUUID();
        when(courseRepository.existsById(id)).thenReturn(true);

        service.deleteById(id);

        verify(courseRepository).existsById(id);
        verify(courseRepository).deleteById(id);
        verifyNoInteractions(courseMapper, courseSettingsRepository);
    }

    @Test
    void delete_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(courseRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).existsById(id);
        verifyNoInteractions(courseMapper, courseSettingsRepository);
    }
}
