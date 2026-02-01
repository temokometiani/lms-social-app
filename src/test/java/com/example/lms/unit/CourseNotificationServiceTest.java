package com.example.lms.unit;

import com.example.lms.course.model.Course;
import com.example.lms.course.service.CourseService;
import com.example.lms.mail.CourseNotificationService;
import com.example.lms.mail.EmailSender;
import com.example.lms.student.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

class CourseNotificationServiceTest {

    private CourseService courseService;
    private StudentService studentService;
    private EmailSender emailSender;
    private CourseNotificationService service;

    @BeforeEach
    void setUp() {
        courseService = mock(CourseService.class);
        studentService = mock(StudentService.class);
        emailSender = mock(EmailSender.class);

        service = new CourseNotificationService(courseService, studentService, emailSender);
    }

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
        verifyNoInteractions(courseService); // optional but fine
    }
}
