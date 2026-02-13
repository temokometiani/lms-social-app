// src/test/java/com/example/lms/unit/LessonServiceImplTest.java
package com.example.lms.unit;

import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.mapper.LessonMapper;
import com.example.lms.lesson.model.ClassroomLesson;
import com.example.lms.lesson.model.Lesson;
import com.example.lms.lesson.model.VideoLesson;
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
        verifyNoMoreInteractions(courseRepository, lessonRepository);
    }
}
