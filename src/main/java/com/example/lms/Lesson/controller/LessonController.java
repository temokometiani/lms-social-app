package com.example.lms.Lesson.controller;

import com.example.lms.Lesson.dto.request.LessonRequestDto;
import com.example.lms.Lesson.dto.response.LessonResponseDto;
import com.example.lms.Lesson.service.in.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class LessonController {

    private final LessonService lessonService;

    @PostMapping("/courses/{courseId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonResponseDto create(@PathVariable UUID courseId, @Valid @RequestBody LessonRequestDto request) {
        return lessonService.create(courseId, request);
    }

    @GetMapping("/courses/{courseId}/lessons")
    public List<LessonResponseDto> getByCourse(@PathVariable UUID courseId) {
        return lessonService.getByCourseId(courseId);
    }

    @GetMapping("/lessons/{id}")
    public LessonResponseDto getById(@PathVariable UUID id) {
        return lessonService.getById(id);
    }

    @PutMapping("/lessons/{id}")
    public LessonResponseDto update(@PathVariable UUID id, @Valid @RequestBody LessonRequestDto request) {
        return lessonService.update(id, request);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        lessonService.delete(id);
    }
}
