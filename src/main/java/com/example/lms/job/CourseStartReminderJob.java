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
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
@Component
@RequiredArgsConstructor
public class CourseStartReminderJob {
    private final CourseService courseService;
    private final CourseNotificationService courseNotificationService;


    @Scheduled(
            cron = "${scheduler.course-start-reminder.cron}",
            zone = "${scheduler.course-start-reminder.zone}"
    )
    public void collectCoursesStartingTomorrow() {
        List<Course> courses = courseService.getUpcomingCourses();


        log.info("Found {} course(s) starting tomorrow ", courses.size());

        //  log the results
        for (Course c : courses) {
            log.info("Course starting tomorrow: id={}, title={}", c.getId(), c.getTitle());

            // send to all enrolled students
            courseNotificationService.notifyEnrolledStudents(c);
        }

    }
}
