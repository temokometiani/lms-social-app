package com.example.lms.course.dto.request;


import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseSettingsRequestDto {

    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Boolean isPublic;
//
//    @NotNull(message = "Course ID is required")
//    private UUID courseId;
}
