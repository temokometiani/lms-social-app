package com.example.lms.unit;

import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.enums.LessonType;
import com.example.lms.lesson.validator.LessonRequestValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class LessonRequestValidatorTest {

    private LessonRequestValidator validator;

    @BeforeEach
    void setUp() {
        validator = new LessonRequestValidator();
    }

    @Test
    void requireAndParseType_whenNull_throwsTypeRequired() {
        assertThatThrownBy(() -> validator.requireAndParseType(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("type is required");
    }

    @Test
    void requireAndParseType_whenBlank_throwsTypeRequired() {
        assertThatThrownBy(() -> validator.requireAndParseType("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("type is required");
    }

    @Test
    void requireAndParseType_whenUnsupported_throwsUnsupportedMessage() {
        assertThatThrownBy(() -> validator.requireAndParseType("audio"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported lesson type: audio");
    }

    @Test
    void requireAndParseType_normalizesToUpperTrimmed() {
        assertThat(validator.requireAndParseType("  video  ")).isEqualTo(LessonType.VIDEO);
        assertThat(validator.requireAndParseType(" classroom ")).isEqualTo(LessonType.CLASSROOM);
    }

    @Test
    void validateForCreate_video_requiresUrl() {
        LessonRequestDto reqMissingUrl = LessonRequestDto.builder()
                .type("VIDEO")
                .title("t")
                .duration(10)
                .url("   ")
                .build();

        assertThatThrownBy(() -> validator.validateForCreate(reqMissingUrl))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("url is required");
    }

    @Test
    void validateForCreate_video_success() {
        LessonRequestDto req = LessonRequestDto.builder()
                .type("VIDEO")
                .url("https://x")
                .build();

        validator.validateForCreate(req);
    }

    @Test
    void validateForCreate_classroom_requiresFields() {
        LessonRequestDto reqMissing = LessonRequestDto.builder()
                .type("CLASSROOM")
                .location(null)
                .room("101")
                .capacity(10)
                .build();

        assertThatThrownBy(() -> validator.validateForCreate(reqMissing))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("location is required");
    }

    @Test
    void validateForCreate_classroom_success() {
        LessonRequestDto req = LessonRequestDto.builder()
                .type("CLASSROOM")
                .location("Tbilisi")
                .room("101")
                .capacity(10)
                .build();

        validator.validateForCreate(req);
    }

    @Test
    void validateForUpdateExpectedType_whenTypeMismatch_throws() {
        LessonRequestDto req = LessonRequestDto.builder()
                .type("VIDEO")
                .url("https://x")
                .build();

        assertThatThrownBy(() -> validator.validateForUpdateExpectedType(req, LessonType.CLASSROOM))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Lesson type mismatch, expected: CLASSROOM, got: VIDEO");
    }

    @Test
    void validateForUpdateExpectedType_whenMatches_validatesFields() {
        LessonRequestDto req = LessonRequestDto.builder()
                .type("CLASSROOM")
                .location("Loc")
                .room("R1")
                .capacity(5)
                .build();

        validator.validateForUpdateExpectedType(req, LessonType.CLASSROOM); // ok
    }

    @Test
    void validateForUpdateExpectedType_whenMatchesButMissingCapacity_throws() {
        LessonRequestDto req = LessonRequestDto.builder()
                .type("CLASSROOM")
                .location("Loc")
                .room("R1")
                .capacity(null)
                .build();

        assertThatThrownBy(() -> validator.validateForUpdateExpectedType(req, LessonType.CLASSROOM))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("capacity is required");
    }
}