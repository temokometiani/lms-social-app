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

    private String type;

    // classroom
    private String location;
    private String room;
    private Integer capacity;

    // video
    private String url;
}
