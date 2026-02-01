package com.example.lms.mail;

import com.example.lms.course.model.Course;
import com.example.lms.course.service.CourseService;
import com.example.lms.student.model.Student;
import com.example.lms.student.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Builds and sends reminder notifications to students.
 * Uses EmailSender which runs async on the mailExecutor thread pool.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class CourseNotificationService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final String SUBJECT_PATTERN = "Reminder: course starts tomorrow - %s";

    private static final String DEFAULT_START_TEXT = "tomorrow";

    private static final String BODY_TEMPLATE = """
            Hello!

            This is a reminder that your course starts tomorrow.

            Course: %s
            Start: %s

            See you soon!
            """;

    private final CourseService courseService;
    private final StudentService studentService;
    private final EmailSender emailSender;

    public void notifyCoursesStartingTomorrow() {
        List<Course> courses = courseService.getUpcomingCourses();
        log.info("Found {} course(s) starting tomorrow", courses.size());

        for (Course course : courses) {
            notifyEnrolledStudents(course);
        }
    }

    public void notifyEnrolledStudents(Course course) {
        UUID courseId = course.getId();
        List<Student> students = studentService.getEnrolledStudents(courseId);

        if (students.isEmpty()) {
            log.info("No enrolled students to notify for courseId={} title='{}'", courseId, course.getTitle());
            return;
        }

        String subject = SUBJECT_PATTERN.formatted(course.getTitle());

        String start = Objects.nonNull(course.getSettings())
                && Objects.nonNull(course.getSettings().getStartDate())
                ? course.getSettings().getStartDate().format(DATE_TIME_FORMATTER)
                : DEFAULT_START_TEXT;

        String body = BODY_TEMPLATE.formatted(course.getTitle(), start);

        students.forEach(student -> emailSender.sendAsync(student.getEmail(), subject, body));

        log.info("Triggered {} reminder email(s) for courseId={} title='{}'",
                students.size(), courseId, course.getTitle());
    }
}
