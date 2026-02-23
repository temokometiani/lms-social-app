package com.example.lms.unit;

import com.example.lms.job.CourseStartReminderJob;
import com.example.lms.mail.CourseNotificationService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class CourseStartReminderJobTest {

    @Test
    void run_callsNotificationService() {
        CourseNotificationService service = mock(CourseNotificationService.class);

        CourseStartReminderJob job = new CourseStartReminderJob(service);

        job.run();

        verify(service).notifyCoursesStartingTomorrow();
        verifyNoMoreInteractions(service);
    }
}