package com.example.lms.unit;

import com.example.lms.course.repository.CourseRepository;
import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.mapper.LessonMapper;
import com.example.lms.lesson.model.Lesson;
import com.example.lms.lesson.repository.LessonRepository;
import com.example.lms.lesson.service.impl.LessonServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LessonServiceImplTest {

    private LessonRepository lessonRepository;
    private CourseRepository courseRepository;
    private LessonMapper lessonMapper;
    private LessonServiceImpl service;

    @BeforeEach
    void setUp() {
        lessonRepository = mock(LessonRepository.class);
        courseRepository = mock(CourseRepository.class);
        lessonMapper = mock(LessonMapper.class);
        service = new LessonServiceImpl(lessonRepository, courseRepository, lessonMapper);
    }

    @Test
    void create_whenCourseMissing_throws_andDoesNotSave() {
        UUID courseId = UUID.randomUUID();
        LessonRequestDto req = LessonRequestDto.builder()
                .type("VIDEO")
                .title("Intro")
                .duration(10)
                .url("https://example.com/video")
                .build();

        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(courseId, req))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).findById(courseId);
        verify(lessonRepository, never()).save(any());
        verifyNoInteractions(lessonMapper);
    }

    @Test
    void getAllByCourseId_whenCourseMissing_throws() {
        UUID courseId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        when(courseRepository.existsById(courseId)).thenReturn(false);

        assertThatThrownBy(() -> service.getAllByCourseId(courseId, pageable))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).existsById(courseId);
        verifyNoInteractions(lessonRepository, lessonMapper);
    }

    @Test
    void getAllByCourseId_returnsPageMappedDtos() {
        UUID courseId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 2);

        Lesson l1 = new Lesson();
        Lesson l2 = new Lesson();

        Page<Lesson> lessonPage = new PageImpl<>(List.of(l1, l2), pageable, 2);

        LessonResponseDto d1 = LessonResponseDto.builder().title("L1").build();
        LessonResponseDto d2 = LessonResponseDto.builder().title("L2").build();

        when(courseRepository.existsById(courseId)).thenReturn(true);
        when(lessonRepository.findAllByCourseId(courseId, pageable)).thenReturn(lessonPage);
        when(lessonMapper.toDto(l1)).thenReturn(d1);
        when(lessonMapper.toDto(l2)).thenReturn(d2);

        Page<LessonResponseDto> result = service.getAllByCourseId(courseId, pageable);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).containsExactly(d1, d2);

        verify(courseRepository).existsById(courseId);
        verify(lessonRepository).findAllByCourseId(courseId, pageable);
        verify(lessonMapper).toDto(l1);
        verify(lessonMapper).toDto(l2);
    }
}
