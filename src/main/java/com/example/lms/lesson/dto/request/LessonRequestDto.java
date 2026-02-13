package com.example.lms.lesson.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer duration;

//    @NotNull(message = "Course ID is required")
//    private UUID courseId;

    @NotBlank(message = "Lesson type is required")
    @Pattern(
            regexp = "CLASSROOM|VIDEO",
            message = "Type must be CLASSROOM or VIDEO"
    )
    private String type;

    // CLASSROOM
    private String location;
    private String room;
    private Integer capacity;

    // VIDEO
    private String url;
}
