package com.example.lms.mail;

import com.example.lms.course.model.Course;
import com.example.lms.student.model.Student;
import com.example.lms.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Builds and sends reminder notifications to students.
 * Uses EmailSender which runs async on the mailExecutor thread pool.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseNotificationService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final StudentRepository studentRepository;
    private final EmailSender emailSender;

    /**
     * Sends reminder emails to all students enrolled in the given course.
     * Each email send runs asynchronously on the custom mail thread pool.
     */
    public void notifyEnrolledStudents(Course course) {
        UUID courseId = course.getId();

        List<Student> students = studentRepository.findStudentsByCourseId(courseId);

        // Avoid duplicates
        Set<String> uniqueEmails = new LinkedHashSet<>();
        for (Student s : students) {
            if (s.getEmail() != null && !s.getEmail().isBlank()) {
                uniqueEmails.add(s.getEmail());
            }
        }

        if (uniqueEmails.isEmpty()) {
            log.info("No enrolled students to notify for courseId={} title='{}'", courseId, course.getTitle());
            return;
        }

        String subject = "Reminder: course starts tomorrow - " + course.getTitle();


        String start = (course.getSettings() != null && course.getSettings().getStartDate() != null)
                ? course.getSettings().getStartDate().format(DT)
                : "tomorrow";

        String body = """
                Hello!

                This is a reminder that your course starts tomorrow.

                Course: %s
                Start: %s

                See you soon!
                """.formatted(course.getTitle(), start);

        for (String email : uniqueEmails) {
            emailSender.sendAsync(email, subject, body);
        }

        log.info("Triggered {} reminder email(s) for courseId={} title='{}'",
                uniqueEmails.size(), courseId, course.getTitle());
    }
}
