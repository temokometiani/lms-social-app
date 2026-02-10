package com.example.lms.unit;

import com.example.lms.course.model.Course;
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
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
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
    void create_whenCourseExists_savesLessonAndReturnsDto() {
        UUID courseId = UUID.randomUUID();

        Course course = Course.builder().id(courseId).title("Course").build();

        LessonRequestDto req = LessonRequestDto.builder()
                .title("Intro")
                .build();

        Lesson saved = Lesson.builder()
                .id(UUID.randomUUID())
                .course(course)
                .build();

        LessonResponseDto dto = LessonResponseDto.builder()
                .id(saved.getId())
                .title("Intro")
                .build();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(saved);
        when(lessonMapper.toDto(saved)).thenReturn(dto);

        LessonResponseDto result = service.create(courseId, req);

        assertThat(result).isEqualTo(dto);

        ArgumentCaptor<Lesson> captor = ArgumentCaptor.forClass(Lesson.class);
        verify(lessonRepository).save(captor.capture());

        Lesson toSave = captor.getValue();
        assertThat(toSave.getCourse()).isEqualTo(course);

        verify(courseRepository).findById(courseId);
        verify(lessonMapper).updateFrom(toSave, req);
        verify(lessonMapper).toDto(saved);

        verifyNoMoreInteractions(lessonRepository, courseRepository, lessonMapper);
    }

    @Test
    void create_whenCourseMissing_throws_andDoesNotSave() {
        UUID courseId = UUID.randomUUID();

        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(courseId, LessonRequestDto.builder().build()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).findById(courseId);
        verify(lessonRepository, never()).save(any());
        verifyNoInteractions(lessonMapper);

        verifyNoMoreInteractions(courseRepository, lessonRepository);
    }

    @Test
    void getById_whenExists_returnsDto() {
        UUID id = UUID.randomUUID();
        Lesson lesson = Lesson.builder().id(id).build();
        LessonResponseDto dto = LessonResponseDto.builder().id(id).build();

        when(lessonRepository.findById(id)).thenReturn(Optional.of(lesson));
        when(lessonMapper.toDto(lesson)).thenReturn(dto);

        LessonResponseDto result = service.getById(id);

        assertThat(result).isEqualTo(dto);

        verify(lessonRepository).findById(id);
        verify(lessonMapper).toDto(lesson);
        verifyNoMoreInteractions(lessonRepository, lessonMapper);
    }

    @Test
    void getById_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Lesson not found");

        verify(lessonRepository).findById(id);
        verifyNoInteractions(lessonMapper);
        verifyNoMoreInteractions(lessonRepository);
    }

    @Test
    void update_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateById(id, LessonRequestDto.builder().build()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Lesson not found");

        verify(lessonRepository).findById(id);
        verifyNoInteractions(lessonMapper);
        verifyNoMoreInteractions(lessonRepository);
    }

    @Test
    void delete_whenExists_deletes() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.existsById(id)).thenReturn(true);

        service.deleteById(id);

        verify(lessonRepository).existsById(id);
        verify(lessonRepository).deleteById(id);
        verifyNoMoreInteractions(lessonRepository);
        verifyNoInteractions(lessonMapper, courseRepository);
    }

    @Test
    void delete_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Lesson not found");

        verify(lessonRepository).existsById(id);
        verify(lessonRepository, never()).deleteById(any());
        verifyNoMoreInteractions(lessonRepository);
        verifyNoInteractions(lessonMapper, courseRepository);
    }
}
