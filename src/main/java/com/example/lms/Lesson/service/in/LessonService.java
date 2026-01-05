package com.example.lms.Lesson.service.in;

import com.example.lms.Lesson.dto.request.LessonRequestDto;
import com.example.lms.Lesson.dto.response.LessonResponseDto;

import java.util.List;
import java.util.UUID;

public interface LessonService {
    LessonResponseDto create(UUID courseId, LessonRequestDto request);

    LessonResponseDto getById(UUID id);

    List<LessonResponseDto> getByCourseId(UUID courseId);

    LessonResponseDto update(UUID id, LessonRequestDto request);

    void delete(UUID id);
}

