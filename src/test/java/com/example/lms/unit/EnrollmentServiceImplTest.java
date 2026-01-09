package com.example.lms.unit;

import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.exception.AlreadyEnrolledException;
import com.example.lms.exception.InsufficientCoinsException;
import com.example.lms.student.dto.request.EnrollmentRequestDto;
import com.example.lms.student.dto.response.EnrollmentResponseDto;
import com.example.lms.student.model.Student;
import com.example.lms.student.model.StudentCourse;
import com.example.lms.student.repository.StudentCourseRepository;
import com.example.lms.student.repository.StudentRepository;
import com.example.lms.student.service.impl.EnrollmentServiceImpl;
import com.example.lms.student.validator.EnrollmentValidator;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock private StudentRepository studentRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private StudentCourseRepository studentCourseRepository;
    @Mock private EnrollmentValidator enrollmentValidator;

    private EnrollmentServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EnrollmentServiceImpl(
                studentRepository,
                courseRepository,
                studentCourseRepository,
                enrollmentValidator
        );
    }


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

        verify(studentCourseRepository, never()).save(any());
        verify(enrollmentValidator).validateNotAlreadyEnrolled(studentId, courseId);

    }

}

