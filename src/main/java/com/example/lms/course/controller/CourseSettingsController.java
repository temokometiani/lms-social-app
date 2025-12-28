package com.example.lms.course.controller;


import com.example.lms.course.dto.request.CourseSettingsRequestDto;
import com.example.lms.course.dto.response.CourseSettingsResponseDto;
import com.example.lms.course.service.in.CourseSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/courses/{courseId}/settings")
public class CourseSettingsController {

    private final CourseSettingsService courseSettingsService;

    @GetMapping
    public CourseSettingsResponseDto get(@PathVariable UUID courseId) {
        return courseSettingsService.getByCourseId(courseId);
    }

    @PutMapping
    public CourseSettingsResponseDto upsert(@PathVariable UUID courseId,
                                            @Valid @RequestBody CourseSettingsRequestDto request) {
        return courseSettingsService.upsert(courseId, request);
    }
}
