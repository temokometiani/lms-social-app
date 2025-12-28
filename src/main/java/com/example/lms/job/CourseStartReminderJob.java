package com.example.lms.job;
import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.mail.CourseNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.example.lms.mail.EmailSender;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Daily job that finds courses starting tomorrow.
 *
 * Next steps (Stage 1):
 *  - for each course, find enrolled students
 *  - send emails via custom thread pool (@Async)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CourseStartReminderJob {
    private final EmailSender emailSender;
    private final CourseRepository courseRepository;
    private final CourseNotificationService courseNotificationService;


    /**
     * Runs every day at 09:00 server time.
     * You can change cron as you like.
     */
    //for real run
    //@Scheduled(cron = "0 0 9 * * *

    //for testing
    @Scheduled(cron = "0 * * * * *")
    public void collectCoursesStartingTomorrow() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        LocalDateTime from = tomorrow.atStartOfDay();
        LocalDateTime to = tomorrow.plusDays(1).atStartOfDay();

        List<Course> courses = courseRepository.findCoursesStartingBetween(from, to);

        log.info("Found {} course(s) starting tomorrow between {} and {}", courses.size(), from, to);

        //  log the results
        for (Course c : courses) {
            log.info("Course starting tomorrow: id={}, title={}", c.getId(), c.getTitle());

            // send to all enrolled students
            courseNotificationService.notifyEnrolledStudents(c);
        }
        //async pool test
        emailSender.sendAsync(
                "test@example.com",
                "Test email",
                "Hello from async mail pool"
        );
    }
}
