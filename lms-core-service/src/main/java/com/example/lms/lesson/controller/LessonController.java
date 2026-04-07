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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/lessons")
public class LessonController {

    private final LessonService lessonService;

    @Operation(summary = "Get lesson by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lesson found",
                    content = @Content(schema = @Schema(implementation = LessonResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Bad request (invalid UUID format)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Lesson not found", content = @Content)
    })
    @GetMapping("/{id}")
    public LessonResponseDto getById(@PathVariable UUID id) {
        return lessonService.getById(id);
    }

    @Operation(summary = "Get lessons by course id (paginated)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lessons returned",
                    content = @Content(schema = @Schema(implementation = LessonResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Course not found", content = @Content)
    })
    @GetMapping("/course/{courseId}")
    public Page<LessonResponseDto> getAllByCourseId(
            @PathVariable UUID courseId,
            @ParameterObject Pageable pageable
    ) {
        return lessonService.getAllByCourseId(courseId, pageable);
    }

    @Operation(summary = "Update lesson (type cannot be changed)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lesson updated",
                    content = @Content(schema = @Schema(implementation = LessonResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "404", description = "Lesson not found", content = @Content)
    })
    @PutMapping("/{id}")
    public LessonResponseDto updateById(@PathVariable UUID id, @Valid @RequestBody LessonRequestDto request) {
        return lessonService.updateById(id, request);
    }

    @Operation(summary = "Delete lesson")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Lesson deleted"),
            @ApiResponse(responseCode = "400", description = "Bad request (invalid UUID format)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Lesson not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable UUID id) {
        lessonService.deleteById(id);
    }
}
