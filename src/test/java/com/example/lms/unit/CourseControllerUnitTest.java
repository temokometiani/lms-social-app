package com.example.lms.unit;

import com.example.lms.course.controller.CourseController;
import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.service.CourseService;
import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.service.LessonService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseControllerUnitTest {

    @Test
    void create_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        LessonService lessonService = mock(LessonService.class);
        CourseController controller = new CourseController(courseService, lessonService);

        CourseRequestDto req = CourseRequestDto.builder().title("Java").build();
        CourseResponseDto expected = CourseResponseDto.builder().title("Java").build();

        when(courseService.create(req)).thenReturn(expected);

        CourseResponseDto result = controller.create(req);

        assertThat(result).isSameAs(expected);
        verify(courseService).create(req);
        verifyNoInteractions(lessonService);
    }

    @Test
    void createLesson_delegatesToLessonService() {
        CourseService courseService = mock(CourseService.class);
        LessonService lessonService = mock(LessonService.class);
        CourseController controller = new CourseController(courseService, lessonService);

        UUID courseId = UUID.randomUUID();
        LessonRequestDto req = LessonRequestDto.builder().type("VIDEO").title("Intro").build();
        LessonResponseDto expected = LessonResponseDto.builder().title("Intro").build();

        when(lessonService.create(courseId, req)).thenReturn(expected);

        LessonResponseDto result = controller.createLesson(courseId, req);

        assertThat(result).isSameAs(expected);
        verify(lessonService).create(courseId, req);
        verifyNoInteractions(courseService);
    }

    @Test
    void getById_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        LessonService lessonService = mock(LessonService.class);
        CourseController controller = new CourseController(courseService, lessonService);

        UUID id = UUID.randomUUID();
        CourseResponseDto expected = CourseResponseDto.builder().id(id).build();
        when(courseService.getById(id)).thenReturn(expected);

        CourseResponseDto result = controller.getById(id);

        assertThat(result).isSameAs(expected);
        verify(courseService).getById(id);
        verifyNoInteractions(lessonService);
    }

    @Test
    void getAll_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        LessonService lessonService = mock(LessonService.class);
        CourseController controller = new CourseController(courseService, lessonService);

        Pageable pageable = mock(Pageable.class);
        @SuppressWarnings("unchecked")
        Page<CourseResponseDto> expected = mock(Page.class);

        when(courseService.getAll(pageable)).thenReturn(expected);

        Page<CourseResponseDto> result = controller.getAll(pageable);

        assertThat(result).isSameAs(expected);
        verify(courseService).getAll(pageable);
        verifyNoInteractions(lessonService);
    }

    @Test
    void updateById_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        LessonService lessonService = mock(LessonService.class);
        CourseController controller = new CourseController(courseService, lessonService);

        UUID id = UUID.randomUUID();
        CourseRequestDto req = CourseRequestDto.builder().title("Updated").build();
        CourseResponseDto expected = CourseResponseDto.builder().id(id).title("Updated").build();

        when(courseService.updateById(id, req)).thenReturn(expected);

        CourseResponseDto result = controller.updateById(id, req);

        assertThat(result).isSameAs(expected);
        verify(courseService).updateById(id, req);
        verifyNoInteractions(lessonService);
    }

    @Test
    void deleteById_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        LessonService lessonService = mock(LessonService.class);
        CourseController controller = new CourseController(courseService, lessonService);

        UUID id = UUID.randomUUID();

        controller.deleteById(id);

        verify(courseService).deleteById(id);
        verifyNoInteractions(lessonService);
    }
}