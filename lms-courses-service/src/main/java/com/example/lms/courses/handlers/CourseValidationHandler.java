package com.example.lms.courses.handlers;

import com.example.lms.courses.constants.ValidationMessages;
import com.sap.cds.services.cds.CqnService;
import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.Before;
import com.sap.cds.services.handler.annotations.ServiceName;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

import static java.util.Objects.isNull;

@Component
@ServiceName("CoursesService")
public class CourseValidationHandler implements EventHandler {

    @Before(event = {CqnService.EVENT_CREATE, CqnService.EVENT_UPDATE}, entity = "CoursesService.Courses")
    public void validateCourse(Map<String, Object> data) {
        Object title = data.get("title");

        if (isNull(title) || title.toString().isBlank()) {
            throw new IllegalArgumentException(ValidationMessages.COURSE_TITLE_MUST_NOT_BE_BLANK);
        }
    }

    @Before(event = {CqnService.EVENT_CREATE, CqnService.EVENT_UPDATE}, entity = "CoursesService.CourseSettings")
    public void validateSettings(Map<String, Object> data) {
        Object startDate = data.get("startDate");
        Object endDate = data.get("endDate");

        if (!isNull(startDate) && !isNull(endDate)) {
            LocalDate start = LocalDate.parse(startDate.toString());
            LocalDate end = LocalDate.parse(endDate.toString());

            if (start.isAfter(end)) {
                throw new IllegalArgumentException(
                        ValidationMessages.START_DATE_MUST_BE_BEFORE_END_DATE
                );
            }
        }
    }
}