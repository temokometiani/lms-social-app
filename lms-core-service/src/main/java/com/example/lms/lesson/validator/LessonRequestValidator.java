package com.example.lms.lesson.validator;

import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.enums.LessonType;
import org.springframework.stereotype.Component;

import static java.util.Objects.isNull;

@Component
public class LessonRequestValidator {

    private static final String IS_REQUIRED = " is required";
    private static final String UNSUPPORTED_LESSON_TYPE = "Unsupported lesson type: ";
    private static final String LESSON_TYPE_MISMATCH = "Lesson type mismatch, expected: ";
    private static final String TYPE = "type";


    public LessonType requireAndParseType(String rawType) {
        String normalized = normalizeType(rawType);

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(TYPE + IS_REQUIRED);
        }

        try {
            return LessonType.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(UNSUPPORTED_LESSON_TYPE + rawType);
        }
    }

    public void validateForCreate(LessonRequestDto request) {
        LessonType type = requireAndParseType(request.getType());
        validateByType(type, request);
    }

    public void validateForUpdateExpectedType(LessonRequestDto request, LessonType expectedType) {
        LessonType actualType = requireAndParseType(request.getType());
        if (actualType != expectedType) {
            throw new IllegalArgumentException(LESSON_TYPE_MISMATCH + expectedType + ", got: " + request.getType());
        }
        validateByType(actualType, request);
    }

    private void validateByType(LessonType type, LessonRequestDto request) {
        switch (type) {
            case CLASSROOM -> {
                requireString(request.getLocation(), "location");
                requireString(request.getRoom(), "room");
                requireInt(request.getCapacity(), "capacity");
            }
            case VIDEO -> requireString(request.getUrl(), "url");
        }
    }

    private String normalizeType(String type) {
        return isNull(type) ? "" : type.trim().toUpperCase();
    }

    private String requireString(String value, String field) {
        if (isNull(value) || value.isBlank()) {
            throw new IllegalArgumentException(field + IS_REQUIRED);
        }
        return value;
    }

    private Integer requireInt(Integer value, String field) {
        if (isNull(value)) {
            throw new IllegalArgumentException(field + IS_REQUIRED);
        }
        return value;
    }
}