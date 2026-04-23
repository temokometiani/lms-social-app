package com.example.lms.courses.constants;

public final class ValidationMessages {

    public static final String COURSE_TITLE_MUST_NOT_BE_BLANK = "Course title must not be blank";
    public static final String LESSON_TITLE_MUST_NOT_BE_BLANK = "Lesson title must not be blank";
    public static final String LESSON_DURATION_MUST_BE_POSITIVE = "Lesson duration must be positive";
    public static final String START_DATE_MUST_BE_BEFORE_END_DATE = "startDate must be before endDate";
    public static final String VIDEO_URL_MUST_NOT_BE_BLANK = "Video lesson url must not be blank";
    public static final String CLASSROOM_ROOM_MUST_NOT_BE_BLANK = "Classroom room must not be blank";
    public static final String CLASSROOM_CAPACITY_MUST_BE_POSITIVE = "Classroom capacity must be positive";

    private ValidationMessages() {
    }
}