package com.example.lms.unit;

import com.example.lms.student.controller.EnrollmentController;
import com.example.lms.student.dto.request.EnrollmentRequestDto;
import com.example.lms.student.dto.response.EnrollmentResponseDto;
import com.example.lms.student.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentControllerUnitTest {

    @Test
    void enrollAndPay_delegatesToService() {
        EnrollmentService service = mock(EnrollmentService.class);
        EnrollmentController controller = new EnrollmentController(service);

        EnrollmentRequestDto req = EnrollmentRequestDto.builder()
                .studentId(UUID.randomUUID())
                .courseId(UUID.randomUUID())
                .build();

        EnrollmentResponseDto expected = EnrollmentResponseDto.builder()
                .studentId(req.getStudentId())
                .courseId(req.getCourseId())
                .build();

        when(service.enrollAndPay(req)).thenReturn(expected);

        EnrollmentResponseDto result = controller.enrollAndPay(req);

        assertThat(result).isSameAs(expected);
        verify(service).enrollAndPay(req);
    }
}