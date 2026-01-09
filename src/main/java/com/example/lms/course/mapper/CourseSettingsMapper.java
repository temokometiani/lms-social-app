//package com.example.lms.course.mapper;
//
//import com.example.lms.course.dto.request.CourseSettingsRequestDto;
//import com.example.lms.course.dto.response.CourseSettingsResponseDto;
//import com.example.lms.course.model.CourseSettings;
//import org.mapstruct.*;
//
//@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
//public interface CourseSettingsMapper {
//
//    @Mapping(target = "courseId", source = "course.id")
//    CourseSettingsResponseDto toDto(CourseSettings entity);
//
//    @Mapping(target = "id", ignore = true)
//    @Mapping(target = "course", ignore = true)
//    void toEntity (@MappingTarget CourseSettings entity, CourseSettingsRequestDto dto);
//}
