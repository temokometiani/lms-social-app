//package com.example.lms.course.controller;
//
//
//import com.example.lms.course.dto.request.CourseSettingsRequestDto;
//import com.example.lms.course.dto.response.CourseSettingsResponseDto;
//import com.example.lms.course.service.CourseSettingsService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.media.Content;
//import io.swagger.v3.oas.annotations.media.Schema;
//import io.swagger.v3.oas.annotations.responses.ApiResponse;
//import io.swagger.v3.oas.annotations.responses.ApiResponses;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/api/v1/courses/{courseId}/settings")
//public class CourseSettingsController {
//
//    private final CourseSettingsService courseSettingsService;
//
//    @Operation(summary = "Get course settings by course id")
//    @ApiResponses({
//            @ApiResponse(responseCode = "200", description = "Settings returned",
//                    content = @Content(schema = @Schema(implementation = CourseSettingsResponseDto.class))),
//            @ApiResponse(responseCode = "404", description = "Course or settings not found",
//                    content = @Content)
//    })
//    @GetMapping
//    public CourseSettingsResponseDto get(@PathVariable UUID courseId) {
//        return courseSettingsService.getByCourseId(courseId);
//    }
//
//    @Operation(summary = "Upsert course settings",
//            description = "Creates settings if missing, otherwise updates existing settings.")
//    @ApiResponses({
//            @ApiResponse(responseCode = "200", description = "Settings upserted",
//                    content = @Content(schema = @Schema(implementation = CourseSettingsResponseDto.class))),
//            @ApiResponse(responseCode = "400", description = "Validation error",
//                    content = @Content),
//            @ApiResponse(responseCode = "404", description = "Course not found",
//                    content = @Content)
//    })
//    @PutMapping
//    public CourseSettingsResponseDto upsert(@PathVariable UUID courseId,
//                                            @Valid @RequestBody CourseSettingsRequestDto request) {
//        return courseSettingsService.upsert(courseId, request);
//    }
//}
