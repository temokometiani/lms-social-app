package com.example.lms.courses.handlers;

import com.example.lms.courses.constants.ValidationMessages;
import com.sap.cds.services.cds.CqnService;
import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.Before;
import com.sap.cds.services.handler.annotations.ServiceName;
import org.springframework.stereotype.Component;

import java.util.Map;

import static java.util.Objects.isNull;

@Component
@ServiceName("CoursesService")
public class LessonValidationHandler implements EventHandler {

    @Before(event = {CqnService.EVENT_CREATE, CqnService.EVENT_UPDATE}, entity = "CoursesService.Lessons")
    public void validateLesson(Map<String, Object> data) {
        Object title = data.get("title");
        Object duration = data.get("duration");

        if (isNull(title) || title.toString().isBlank()) {
            throw new IllegalArgumentException(ValidationMessages.LESSON_TITLE_MUST_NOT_BE_BLANK);
        }

        if (duration instanceof Number number && number.intValue() <= 0) {
            throw new IllegalArgumentException(ValidationMessages.LESSON_DURATION_MUST_BE_POSITIVE);
        }
    }

    @Before(event = {CqnService.EVENT_CREATE, CqnService.EVENT_UPDATE}, entity = "CoursesService.VideoLessons")
    public void validateVideoLesson(Map<String, Object> data) {
        Object url = data.get("url");

        if (isNull(url) || url.toString().isBlank()) {
            throw new IllegalArgumentException(ValidationMessages.VIDEO_URL_MUST_NOT_BE_BLANK);
        }
    }

    @Before(event = {CqnService.EVENT_CREATE, CqnService.EVENT_UPDATE}, entity = "CoursesService.ClassroomLessons")
    public void validateClassroomLesson(Map<String, Object> data) {
        Object room = data.get("room");
        Object capacity = data.get("capacity");

        if (isNull(room) || room.toString().isBlank()) {
            throw new IllegalArgumentException(ValidationMessages.CLASSROOM_ROOM_MUST_NOT_BE_BLANK);
        }

        if (capacity instanceof Number number && number.intValue() <= 0) {
            throw new IllegalArgumentException(ValidationMessages.CLASSROOM_CAPACITY_MUST_BE_POSITIVE);
        }
    }
}