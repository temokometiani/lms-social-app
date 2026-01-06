package com.example.lms.course.mapper;

import com.example.lms.course.dto.request.CourseSettingsRequestDto;
import com.example.lms.course.dto.response.CourseSettingsResponseDto;
import com.example.lms.course.model.CourseSettings;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseSettingsMapper {

    @Mapping(target = "courseId", source = "course.id")
    CourseSettingsResponseDto toResponseDto(CourseSettings entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
        // course is set in service
    void applyToEntity(@MappingTarget CourseSettings entity, CourseSettingsRequestDto dto);
}
