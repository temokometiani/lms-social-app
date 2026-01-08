package com.example.lms.Lesson.mapper;


import com.example.lms.Lesson.dto.request.LessonRequestDto;
import com.example.lms.Lesson.dto.response.LessonResponseDto;
import com.example.lms.Lesson.model.Lesson;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LessonMapper {

    @Mapping(target = "courseId", source = "course.id")
    LessonResponseDto toDto(Lesson entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    void toEntities (@MappingTarget Lesson entity, LessonRequestDto dto);
}
