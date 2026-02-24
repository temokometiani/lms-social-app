package com.example.lms.unit;

import com.example.lms.course.model.Course;
import com.example.lms.course.model.CourseSettings;
import com.example.lms.course.service.CourseService;
import com.example.lms.mail.CourseNotificationService;
import com.example.lms.mail.EmailSender;
import com.example.lms.mail.LocalizedEmailComposer;
import com.example.lms.student.model.Student;
import com.example.lms.student.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

class CourseNotificationServiceTest {

    private CourseService courseService;
    private StudentService studentService;
    private EmailSender emailSender;
    private LocalizedEmailComposer localizedEmailComposer;

    private CourseNotificationService service;

    @BeforeEach
    void setUp() {
        courseService = mock(CourseService.class);
        studentService = mock(StudentService.class);
        emailSender = mock(EmailSender.class);
        localizedEmailComposer = mock(LocalizedEmailComposer.class);

        service = new CourseNotificationService(courseService, studentService, emailSender, localizedEmailComposer);
    }

    @Test
    void notifyEnrolledStudents_whenNoStudents_doesNothing() {
        UUID courseId = UUID.randomUUID();

        Course course = Course.builder()
                .id(courseId)
                .title("Empty")
                .build();

        when(studentService.getEnrolledStudents(courseId)).thenReturn(List.of());

        service.notifyEnrolledStudents(course);

        verify(studentService).getEnrolledStudents(courseId);
        verifyNoInteractions(emailSender);
        verifyNoInteractions(localizedEmailComposer);
    }

    @Test
    void notifyEnrolledStudents_whenStudentsExist_callsComposerAndSendsEmails() {
        UUID courseId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2026, 2, 14, 9, 0);

        Course course = Course.builder()
                .id(courseId)
                .title("Java 21")
                .settings(CourseSettings.builder().startDate(start).build())
                .build();

        Student s1 = Student.builder().email("a@a.com").firstName("A").locale("en").build();
        Student s2 = Student.builder().email("b@b.com").firstName("B").locale("ka").build();

        when(studentService.getEnrolledStudents(courseId)).thenReturn(List.of(s1, s2));

        when(localizedEmailComposer.courseReminderSubject(s1, "Java 21")).thenReturn("sub1");
        when(localizedEmailComposer.courseReminderBody(s1, "Java 21", start)).thenReturn("body1");

        when(localizedEmailComposer.courseReminderSubject(s2, "Java 21")).thenReturn("sub2");
        when(localizedEmailComposer.courseReminderBody(s2, "Java 21", start)).thenReturn("body2");

        service.notifyEnrolledStudents(course);

        verify(localizedEmailComposer).courseReminderSubject(s1, "Java 21");
        verify(localizedEmailComposer).courseReminderBody(s1, "Java 21", start);
        verify(emailSender).sendAsync("a@a.com", "sub1", "body1");

        verify(localizedEmailComposer).courseReminderSubject(s2, "Java 21");
        verify(localizedEmailComposer).courseReminderBody(s2, "Java 21", start);
        verify(emailSender).sendAsync("b@b.com", "sub2", "body2");

        verifyNoMoreInteractions(emailSender, localizedEmailComposer);
    }

    @Test
    void notifyEnrolledStudents_whenCourseSettingsNull_passesNullStartDateToComposer() {
        UUID courseId = UUID.randomUUID();

        Course course = Course.builder()
                .id(courseId)
                .title("No settings")
                .settings(null)
                .build();

        Student s1 = Student.builder().email("a@a.com").firstName("A").locale("en").build();

        when(studentService.getEnrolledStudents(courseId)).thenReturn(List.of(s1));

        when(localizedEmailComposer.courseReminderSubject(s1, "No settings")).thenReturn("sub");
        when(localizedEmailComposer.courseReminderBody(s1, "No settings", null)).thenReturn("body");

        service.notifyEnrolledStudents(course);

        verify(localizedEmailComposer).courseReminderBody(s1, "No settings", null);
        verify(emailSender).sendAsync("a@a.com", "sub", "body");
    }

    @Test
    void notifyEnrolledStudents_whenStudentHasNullLocale_stillSends() {
        UUID courseId = UUID.randomUUID();

        Course course = Course.builder()
                .id(courseId)
                .title("Java")
                .build();

        Student s = Student.builder()
                .email("x@x.com")
                .firstName("A")
                .locale(null)
                .build();

        when(studentService.getEnrolledStudents(courseId)).thenReturn(List.of(s));
        when(localizedEmailComposer.courseReminderSubject(s, "Java")).thenReturn("sub");
        when(localizedEmailComposer.courseReminderBody(s, "Java", null)).thenReturn("body");

        service.notifyEnrolledStudents(course);

        verify(emailSender).sendAsync("x@x.com", "sub", "body");
    }
}
