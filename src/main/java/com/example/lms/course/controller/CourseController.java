package com.example.lms.course.controller;

import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.service.CourseService;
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
@RequestMapping("/api/v1/courses")
public class CourseController {

    private final CourseService courseService;


    @Operation(summary = "Create course (also creates settings)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Course created",
                    content = @Content(schema = @Schema(implementation = CourseResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponseDto create(@Valid @RequestBody CourseRequestDto request) {
        return courseService.create(request);
    }


    @Operation(summary = "Get course by id (includes settings)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Course returned",
                    content = @Content(schema = @Schema(implementation = CourseResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Bad request (invalid UUID format)",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Course not found", content = @Content)
    })
    @GetMapping("/{id}")
    public CourseResponseDto getById(@PathVariable UUID id) {
        return courseService.getById(id);
    }


    @Operation(summary = "Get all courses (includes settings)")
    @ApiResponse(responseCode = "200", description = "Courses returned")
    @GetMapping
    public List<CourseResponseDto> getAll() {
        return courseService.getAll();
    }


    @Operation(summary = "Update course (also updates settings)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Course updated",
                    content = @Content(schema = @Schema(implementation = CourseResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Bad request (invalid UUID / validation error)",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Course not found", content = @Content)
    })
    @PutMapping("/{id}")
    public CourseResponseDto update(@PathVariable UUID id, @Valid @RequestBody CourseRequestDto request) {
        return courseService.update(id, request);
    }


    @Operation(summary = "Delete course by id")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deleted"),
            @ApiResponse(responseCode = "400", description = "Bad request (invalid UUID format)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Course not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        courseService.delete(id);
    }
}
