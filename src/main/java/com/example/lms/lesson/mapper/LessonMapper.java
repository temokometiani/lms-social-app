package com.example.lms.lesson.mapper;

import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.enums.LessonType;
import com.example.lms.lesson.model.ClassroomLesson;
import com.example.lms.lesson.model.Lesson;
import com.example.lms.lesson.model.VideoLesson;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LessonMapper {


    default LessonResponseDto toDto(Lesson entity) {

        LessonResponseDto.LessonResponseDtoBuilder builder =
                LessonResponseDto.builder()
                        .id(entity.getId())
                        .title(entity.getTitle())
                        .duration(entity.getDuration())
                        .courseId(entity.getCourseId());

        if (entity instanceof ClassroomLesson classroomLesson) {
            builder.type(LessonType.CLASSROOM)
                    .location(classroomLesson.getLocation())
                    .room(classroomLesson.getRoom())
                    .capacity(classroomLesson.getCapacity());

        } else if (entity instanceof VideoLesson videoLesson) {
            builder.type(LessonType.VIDEO)
                    .url(videoLesson.getUrl());

        } else {
            throw new IllegalStateException(
                    "Unsupported lesson type: " + entity.getClass());
        }

        return builder.build();
    }
}