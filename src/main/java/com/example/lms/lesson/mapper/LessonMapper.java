package com.example.lms.lesson.mapper;


import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.model.Lesson;
import org.mapstruct.*;

import java.util.List;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LessonMapper {

    @Mapping(target = "courseId", source = "course.id")
    LessonResponseDto toDto(Lesson entity);

    List<LessonResponseDto> toDtos(List<Lesson> lessons);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    void updateFrom (@MappingTarget Lesson entity, LessonRequestDto dto);
}
