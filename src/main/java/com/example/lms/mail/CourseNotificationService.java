package com.example.lms.mail;

import com.example.lms.course.model.Course;
import com.example.lms.course.service.CourseService;
import com.example.lms.student.model.Student;
import com.example.lms.student.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class CourseNotificationService {

    private final CourseService courseService;
    private final StudentService studentService;
    private final EmailSender emailSender;
    private final LocalizedEmailComposer localizedEmailComposer;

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

        LocalDateTime startDate = Optional.ofNullable(course.getSettings())
                .map(settings -> settings.getStartDate())
                .orElse(null);

        for (Student student : students) {
            String subject = localizedEmailComposer.courseReminderSubject(student, course.getTitle());
            String body = localizedEmailComposer.courseReminderBody(student, course.getTitle(), startDate);

            emailSender.sendAsync(student.getEmail(), subject, body);
        }

        log.info("Triggered {} reminder email(s) for courseId={} title='{}'",
                students.size(), courseId, course.getTitle());
    }
}
