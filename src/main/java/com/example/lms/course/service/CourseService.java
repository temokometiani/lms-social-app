package com.example.lms.course.service;

import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.model.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface CourseService {
    CourseResponseDto create(CourseRequestDto request);

    CourseResponseDto getById(UUID id);

    Page<CourseResponseDto> getAll(Pageable pageable);

    CourseResponseDto updateById(UUID id, CourseRequestDto request);

    void deleteById(UUID id);

    List<Course> getUpcomingCourses();

}
