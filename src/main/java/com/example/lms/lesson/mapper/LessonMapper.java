package com.example.lms.lesson.mapper;

import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.model.ClassroomLesson;
import com.example.lms.lesson.model.Lesson;
import com.example.lms.lesson.model.VideoLesson;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LessonMapper {

    default LessonResponseDto toDto(Lesson entity) {
        LessonResponseDto.LessonResponseDtoBuilder b = LessonResponseDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .duration(entity.getDuration())
                .courseId(entity.getCourse() == null ? null : entity.getCourse().getId());

        if (entity instanceof ClassroomLesson cl) {
            return b.type("CLASSROOM")
                    .location(cl.getLocation())
                    .room(cl.getRoom())
                    .capacity(cl.getCapacity())
                    .build();
        }

        if (entity instanceof VideoLesson vl) {
            return b.type("VIDEO")
                    .url(vl.getUrl())
                    .build();
        }

        return b.type("UNKNOWN").build();
    }

    default List<LessonResponseDto> toDtos(List<Lesson> lessons) {
        return lessons.stream().map(this::toDto).toList();
    }
}
