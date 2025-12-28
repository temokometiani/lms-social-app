package com.example.lms.course.mapper;


import com.example.lms.course.dto.request.LessonRequestDto;
import com.example.lms.course.dto.response.LessonResponseDto;
import com.example.lms.course.model.Lesson;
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
