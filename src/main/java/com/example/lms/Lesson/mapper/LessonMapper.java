package com.example.lms.Lesson.mapper;


import com.example.lms.Lesson.dto.request.LessonRequestDto;
import com.example.lms.Lesson.dto.response.LessonResponseDto;
import com.example.lms.Lesson.model.Lesson;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LessonMapper {

    @Mapping(target = "courseId", source = "course.id")
    LessonResponseDto toResponseDto(Lesson entity);

    // same as your applyToEntity()
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true) // course is set in service
    void applyToEntity(@MappingTarget Lesson entity, LessonRequestDto dto);
}
