package com.example.lms.unit;

import com.example.lms.course.model.Course;
import com.example.lms.course.model.CourseSettings;
import com.example.lms.mail.CourseNotificationService;
import com.example.lms.mail.EmailSender;
import com.example.lms.student.model.Student;
import com.example.lms.student.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

/**
 * Unit tests for CourseNotificationService.
 *
 * Goal:
 *  it should fetch students by courseId, ignore null/blank emails, call EmailSender.sendAsync for each unique valid email
 */
class CourseNotificationServiceTest {

    private StudentService studentService;// mock
    private EmailSender emailSender;             // mock
    private CourseNotificationService service;   // class under test

    @BeforeEach
    void setUp() {
        studentService = mock(StudentService.class);
        emailSender = mock(EmailSender.class);
        service = new CourseNotificationService(studentService, emailSender);
    }



    /**
     * When no students enrolled:
     * Expect:
     * no email sends at all
     */
    @Test
    void notifyEnrolledStudents_whenNoStudents_doesNothing() {
        UUID courseId = UUID.randomUUID();

        Course course = Course.builder()
                .id(courseId)
                .title("Empty course")
                .build();

        when(studentService.getEnrolledStudents(courseId)).thenReturn(List.of());

        service.notifyEnrolledStudents(course);

        verifyNoInteractions(emailSender);
    }
}
