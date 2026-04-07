package com.example.lms.student.controller;

import com.example.lms.student.dto.request.EnrollmentRequestDto;
import com.example.lms.student.dto.response.EnrollmentResponseDto;
import com.example.lms.student.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @Operation(summary = "Enroll student and pay for course",
            description = "Enrolls a student into a course and deducts coins from the student balance.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Enrollment created",
                    content = @Content(schema = @Schema(implementation = EnrollmentResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error / insufficient coins",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Student or course not found",
                    content = @Content),
            @ApiResponse(responseCode = "409", description = "Student already enrolled",
                    content = @Content),
            @ApiResponse(responseCode = "422", description = "Insufficient coins",
                    content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponseDto enrollAndPay(@Valid @RequestBody EnrollmentRequestDto request) {
        return enrollmentService.enrollAndPay(request);
    }
}
