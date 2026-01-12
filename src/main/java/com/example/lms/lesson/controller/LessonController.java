package com.example.lms.lesson.controller;

import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    @Operation(summary = "Create lesson for course")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Lesson created",
                    content = @Content(schema = @Schema(implementation = LessonResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content)
    })
    @PostMapping("/courses/{courseId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonResponseDto create(@PathVariable UUID courseId, @Valid @RequestBody LessonRequestDto request) {
        return lessonService.create(courseId, request);
    }

    @Operation(summary = "Get lessons by course id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lessons returned",
                    content = @Content(schema = @Schema(implementation = LessonResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Bad request (invalid UUID format)",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content)
    })
    @GetMapping("/courses/{courseId}/lessons")
    public List<LessonResponseDto> getByCourse(@PathVariable UUID courseId) {
        return lessonService.getAllByCourseId(courseId);
    }

    @Operation(summary = "Get lesson by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lesson found",
                    content = @Content(schema = @Schema(implementation = LessonResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Bad request (invalid UUID format)",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Lesson not found",
                    content = @Content)
    })
    @GetMapping("/lessons/{id}")
    public LessonResponseDto getById(@PathVariable UUID id) {
        return lessonService.getById(id);
    }

    @Operation(summary = "Update lesson")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lesson updated",
                    content = @Content(schema = @Schema(implementation = LessonResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Lesson not found",
                    content = @Content)
    })
    @PutMapping("/lessons/{id}")
    public LessonResponseDto update(@PathVariable UUID id, @Valid @RequestBody LessonRequestDto request) {
        return lessonService.update(id, request);
    }

    @Operation(summary = "Delete lesson")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Lesson deleted"),
            @ApiResponse(responseCode = "400", description = "Bad request (invalid UUID format)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Lesson not found",
                    content = @Content)
    })
    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        lessonService.delete(id);
    }
}
