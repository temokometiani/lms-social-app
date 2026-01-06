package com.example.lms.course.mapper;


import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.model.Course;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseMapper {

    Course toEntity(CourseRequestDto dto);

    CourseResponseDto toResponseDto(Course entity);

    List<CourseResponseDto> toResponseDtos(List<Course> entities);
}