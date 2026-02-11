package com.example.lms.unit;

import com.example.lms.course.service.CourseService;
import com.example.lms.exception.AlreadyEnrolledException;
import com.example.lms.student.dto.request.EnrollmentRequestDto;
import com.example.lms.student.repository.StudentCourseRepository;
import com.example.lms.student.service.StudentService;
import com.example.lms.student.service.impl.EnrollmentServiceImpl;
import com.example.lms.student.validator.EnrollmentValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock
    private StudentService studentService;

    @Mock
    private CourseService courseService;

    @Mock
    private StudentCourseRepository studentCourseRepository;

    @Mock
    private EnrollmentValidator enrollmentValidator;

    @InjectMocks
    private EnrollmentServiceImpl service;

    @Test
    void enrollAndPay_alreadyEnrolled_throws_andDoesNotSave() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        doThrow(new AlreadyEnrolledException("Student already enrolled in course: " + courseId))
                .when(enrollmentValidator).validateNotAlreadyEnrolled(studentId, courseId);

        EnrollmentRequestDto req = EnrollmentRequestDto.builder()
                .studentId(studentId)
                .courseId(courseId)
                .build();

        assertThatThrownBy(() -> service.enrollAndPay(req))
                .isInstanceOf(AlreadyEnrolledException.class);

        verify(enrollmentValidator).validateNotAlreadyEnrolled(studentId, courseId);
        verifyNoMoreInteractions(enrollmentValidator);

        verify(studentCourseRepository, never()).save(any());

        // fails before any loading happens
        verifyNoInteractions(studentService, courseService);
        verifyNoMoreInteractions(studentCourseRepository);
    }
}
