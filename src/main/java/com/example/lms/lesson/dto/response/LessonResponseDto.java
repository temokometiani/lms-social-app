package com.example.lms.lesson.dto.response;

import lombok.*;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonResponseDto {
    private UUID id;
    private String title;
    private Integer duration;
    private UUID courseId;
}
