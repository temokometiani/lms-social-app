package com.example.lms.unit;

import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.enums.LessonType;
import com.example.lms.lesson.mapper.LessonMapper;
import com.example.lms.lesson.model.ClassroomLesson;
import com.example.lms.lesson.model.VideoLesson;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class LessonMapperTest {

    private final LessonMapper mapper = Mappers.getMapper(LessonMapper.class);

    @Test
    void toDto_classroomLesson_mapsCorrectly() {
        ClassroomLesson lesson = ClassroomLesson.builder()
                .id(UUID.randomUUID())
                .title("Class")
                .duration(60)
                .location("Room A")
                .room("101")
                .capacity(30)
                .build();

        LessonResponseDto dto = mapper.toDto(lesson);

        assertThat(dto.getType()).isEqualTo(LessonType.CLASSROOM);
        assertThat(dto.getLocation()).isEqualTo("Room A");
        assertThat(dto.getRoom()).isEqualTo("101");
        assertThat(dto.getCapacity()).isEqualTo(30);
    }

    @Test
    void toDto_videoLesson_mapsCorrectly() {
        VideoLesson lesson = VideoLesson.builder()
                .id(UUID.randomUUID())
                .title("Video")
                .duration(10)
                .url("http://video")
                .build();

        LessonResponseDto dto = mapper.toDto(lesson);

        assertThat(dto.getType()).isEqualTo(LessonType.VIDEO);
        assertThat(dto.getUrl()).isEqualTo("http://video");
    }

    @Test
    void toDto_unknownType_throws() {
        var unknown = new com.example.lms.lesson.model.Lesson() {};

        assertThatThrownBy(() -> mapper.toDto(unknown))
                .isInstanceOf(IllegalStateException.class);
    }
}