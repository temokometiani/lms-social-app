package com.example.lms.unit;

import com.example.lms.lesson.controller.LessonController;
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
class LessonControllerUnitTest {

    @Test
    void getById_delegatesToService() {
        LessonService service = mock(LessonService.class);
        LessonController controller = new LessonController(service);

        UUID id = UUID.randomUUID();
        LessonResponseDto expected = LessonResponseDto.builder().id(id).title("Intro").build();
        when(service.getById(id)).thenReturn(expected);

        LessonResponseDto result = controller.getById(id);

        assertThat(result).isSameAs(expected);
        verify(service).getById(id);
    }

    @Test
    void getAllByCourseId_delegatesToService() {
        LessonService service = mock(LessonService.class);
        LessonController controller = new LessonController(service);

        UUID courseId = UUID.randomUUID();
        Pageable pageable = mock(Pageable.class);
        @SuppressWarnings("unchecked")
        Page<LessonResponseDto> expected = mock(Page.class);

        when(service.getAllByCourseId(courseId, pageable)).thenReturn(expected);

        Page<LessonResponseDto> result = controller.getAllByCourseId(courseId, pageable);

        assertThat(result).isSameAs(expected);
        verify(service).getAllByCourseId(courseId, pageable);
    }

    @Test
    void updateById_delegatesToService() {
        LessonService service = mock(LessonService.class);
        LessonController controller = new LessonController(service);

        UUID id = UUID.randomUUID();
        LessonRequestDto req = LessonRequestDto.builder().type("VIDEO").title("New").duration(10).url("u").build();
        LessonResponseDto expected = LessonResponseDto.builder().id(id).title("New").build();

        when(service.updateById(id, req)).thenReturn(expected);

        LessonResponseDto result = controller.updateById(id, req);

        assertThat(result).isSameAs(expected);
        verify(service).updateById(id, req);
    }

    @Test
    void deleteById_delegatesToService() {
        LessonService service = mock(LessonService.class);
        LessonController controller = new LessonController(service);

        UUID id = UUID.randomUUID();
        controller.deleteById(id);

        verify(service).deleteById(id);
    }
}