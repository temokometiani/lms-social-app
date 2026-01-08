package com.example.lms.unit;

import com.example.lms.course.model.Course;
import com.example.lms.course.model.CourseSettings;
import com.example.lms.mail.CourseNotificationService;
import com.example.lms.mail.EmailSender;
import com.example.lms.student.model.Student;
import com.example.lms.student.repository.StudentRepository;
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
 *  it should fetch students by courseId,deduplicate emails, ignore null/blank emails, call EmailSender.sendAsync for each unique valid email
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
     * When multiple students are enrolled:
     * duplicates should be removed,blank/null emails should be ignored
     * Expect:
     * sendAsync called exactly once per unique email
     */
    @Test
    void notifyEnrolledStudents_sendsToUniqueEmails_only() {
        UUID courseId = UUID.randomUUID();

        Course course = Course.builder()
                .id(courseId)
                .title("DPT")
                .settings(CourseSettings.builder()
                        .startDate(LocalDateTime.now().plusDays(1))
                        .build())
                .build();

        Student s1 = Student.builder().email("a@test.com").build();
        Student s2 = Student.builder().email("a@test.com").build(); // duplicate
        Student s3 = Student.builder().email("b@test.com").build();
        Student s4 = Student.builder().email("  ").build(); // blank -> ignore
        Student s5 = Student.builder().email(null).build();  // null -> ignore

        when(studentService.getEnrolledStudents(courseId))
                .thenReturn(List.of(s1, s2, s3, s4, s5));

        service.notifyEnrolledStudents(course);

        // verify only unique valid emails used
        verify(emailSender, times(1)).sendAsync(eq("a@test.com"), anyString(), anyString());
        verify(emailSender, times(1)).sendAsync(eq("b@test.com"), anyString(), anyString());

        // total calls should be exactly 2 (a + b)
        verify(emailSender, times(2)).sendAsync(anyString(), anyString(), anyString());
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
