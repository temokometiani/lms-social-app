package com.example.lms.Lesson.mapper;


import com.example.lms.Lesson.dto.request.LessonRequestDto;
import com.example.lms.Lesson.dto.response.LessonResponseDto;
import com.example.lms.Lesson.model.Lesson;
import org.springframework.stereotype.Component;

@Component
public class LessonMapper {

    public LessonResponseDto toResponseDto(Lesson entity) {
        return LessonResponseDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .duration(entity.getDuration())
                .courseId(entity.getCourse() != null ? entity.getCourse().getId() : null)
                .build();
    }

    public void applyToEntity(Lesson entity, LessonRequestDto dto) {
        entity.setTitle(dto.getTitle());
        entity.setDuration(dto.getDuration());
        // course is set in service
    }
}
