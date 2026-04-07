package com.example.lms.lesson.dto.response;

import com.example.lms.lesson.enums.LessonType;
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

    private LessonType type;

    // classroom
    private String location;
    private String room;
    private Integer capacity;

    // video
    private String url;
}
