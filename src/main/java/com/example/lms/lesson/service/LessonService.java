package com.example.lms.lesson.service;

import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LessonService {

    LessonResponseDto create(UUID courseId, LessonRequestDto request);

    LessonResponseDto getById(UUID id);

    Page<LessonResponseDto> getAllByCourseId(UUID courseId, Pageable pageable);

    LessonResponseDto updateById(UUID id, LessonRequestDto request);

    void deleteById(UUID id);
}
