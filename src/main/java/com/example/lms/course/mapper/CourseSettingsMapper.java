package com.example.lms.course.mapper;

import com.example.lms.course.dto.request.CourseSettingsRequestDto;
import com.example.lms.course.dto.response.CourseSettingsResponseDto;
import com.example.lms.course.model.CourseSettings;
import org.springframework.stereotype.Component;

@Component
public class CourseSettingsMapper {

    public CourseSettingsResponseDto toResponseDto(CourseSettings entity) {
        return CourseSettingsResponseDto.builder()
                .id(entity.getId())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .isPublic(entity.getIsPublic())
                .courseId(entity.getCourse() != null ? entity.getCourse().getId() : null)
                .build();
    }


     //Applies request data to an existing settings entity (for update/upsert).
     // course is set in service, not here.

    public void applyToEntity(CourseSettings entity, CourseSettingsRequestDto dto) {
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setIsPublic(dto.getIsPublic());
    }
}
