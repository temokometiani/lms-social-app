package com.example.lms.course.service.in;

import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;

import java.util.List;
import java.util.UUID;

public interface CourseService {
    CourseResponseDto create(CourseRequestDto request);

    CourseResponseDto getById(UUID id);

    List<CourseResponseDto> getAll();

    CourseResponseDto update(UUID id, CourseRequestDto request);

    void delete(UUID id);
}
