package com.example.lms.job;
import com.example.lms.course.model.Course;
import com.example.lms.course.service.CourseService;
import com.example.lms.mail.CourseNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class CourseStartReminderJob {
    private final CourseService courseService;
    private final CourseNotificationService courseNotificationService;

    @Scheduled(
            cron = "${scheduler.course-start-reminder.cron}",
            zone = "${scheduler.course-start-reminder.zone}"
    )
    public void run() {
        log.info("CourseStartReminderJob started");
        courseNotificationService.notifyCoursesStartingTomorrow();
        log.info("CourseStartReminderJob finished");
    }
}
