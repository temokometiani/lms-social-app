package com.example.lms.course.mapper;


import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.model.Course;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "settings", ignore = true)
    Course toEntity(CourseRequestDto dto);

    @Mapping(target = "startDate", source = "settings.startDate")
    @Mapping(target = "endDate", source = "settings.endDate")
    @Mapping(target = "isPublic", source = "settings.isPublic")
    CourseResponseDto toDto(Course entity);

    List<CourseResponseDto> toDtos(List<Course> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "settings", ignore = true)
    void updateEntity(@MappingTarget Course entity, CourseRequestDto dto);
}