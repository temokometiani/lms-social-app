package com.example.lms.course.mapper;


import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.model.Course;
import org.mapstruct.*;

import java.util.List;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "settings", ignore = true)
    Course toEntity(CourseRequestDto dto);

    @Mapping(target = "startDate", source = "settings.startDate")
    @Mapping(target = "endDate", source = "settings.endDate")
    @Mapping(target = "isPublic", source = "settings.isPublic")
    CourseResponseDto toDto(Course course);

    List<CourseResponseDto> toDtos(List<Course> courses);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "settings", ignore = true)
    void updateEntity(@MappingTarget Course entity, CourseRequestDto dto);
}