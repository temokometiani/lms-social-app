package com.example.lms.lesson.service;

import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;

import java.util.List;
import java.util.UUID;

public interface LessonService {

    LessonResponseDto create(UUID courseId, LessonRequestDto request);

    LessonResponseDto getById(UUID id);

    List<LessonResponseDto> getAllByCourseId(UUID courseId);

    LessonResponseDto updateById(UUID id, LessonRequestDto request);

    void deleteById(UUID id);
}
