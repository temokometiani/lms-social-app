package com.example.lms.course.mapper;


import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.model.Course;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CourseMapper {

    public Course toEntity(CourseRequestDto dto) {
        return Course.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .coinsPaid(dto.getCoinsPaid())
                .build();
    }

    public CourseResponseDto toResponseDto(Course entity) {
        return CourseResponseDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .price(entity.getPrice())
                .coinsPaid(entity.getCoinsPaid())
                .build();
    }
    public List<CourseResponseDto> toResponseDtos(List<Course> entities) {
        return entities.stream()
                .map(this::toResponseDto)
                .toList();
    }
}