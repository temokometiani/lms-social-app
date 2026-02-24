package com.example.lms.unit;

import com.example.lms.student.controller.StudentController;
import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentControllerUnitTest {

    @Test
    void create_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentController controller = new StudentController(service);

        StudentRequestDto req = StudentRequestDto.builder().email("a@a.com").build();
        StudentResponseDto expected = StudentResponseDto.builder().email("a@a.com").build();

        when(service.create(req)).thenReturn(expected);

        StudentResponseDto result = controller.create(req);

        assertThat(result).isSameAs(expected);
        verify(service).create(req);
    }

    @Test
    void getById_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentController controller = new StudentController(service);

        UUID id = UUID.randomUUID();
        StudentResponseDto expected = StudentResponseDto.builder().id(id).build();

        when(service.getById(id)).thenReturn(expected);

        StudentResponseDto result = controller.getById(id);

        assertThat(result).isSameAs(expected);
        verify(service).getById(id);
    }

    @Test
    void getAll_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentController controller = new StudentController(service);

        Pageable pageable = mock(Pageable.class);
        @SuppressWarnings("unchecked")
        Page<StudentResponseDto> expected = mock(Page.class);

        when(service.getAll(pageable)).thenReturn(expected);

        Page<StudentResponseDto> result = controller.getAll(pageable);

        assertThat(result).isSameAs(expected);
        verify(service).getAll(pageable);
    }

    @Test
    void updateById_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentController controller = new StudentController(service);

        UUID id = UUID.randomUUID();
        StudentRequestDto req = StudentRequestDto.builder().email("new@a.com").build();
        StudentResponseDto expected = StudentResponseDto.builder().id(id).email("new@a.com").build();

        when(service.updateById(id, req)).thenReturn(expected);

        StudentResponseDto result = controller.updateById(id, req);

        assertThat(result).isSameAs(expected);
        verify(service).updateById(id, req);
    }

    @Test
    void deleteById_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentController controller = new StudentController(service);

        UUID id = UUID.randomUUID();
        controller.deleteById(id);

        verify(service).deleteById(id);
    }
}