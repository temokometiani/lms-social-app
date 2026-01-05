package com.example.lms.student.mapper;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.model.Student;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class StudentMapper {

    public Student toEntity(StudentRequestDto dto) {
        return Student.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .dateOfBirth(dto.getDateOfBirth())
                .coins(dto.getCoins() != null ? dto.getCoins() : BigDecimal.ZERO)
                .build();
    }

    public StudentResponseDto toResponseDto(Student entity) {
        return StudentResponseDto.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .dateOfBirth(entity.getDateOfBirth())
                .coins(entity.getCoins())
                .build();
    }


    public List<StudentResponseDto> toResponseDtos(List<Student> entities) {
        return entities.stream()
                .map(this::toResponseDto)
                .toList();
    }

}
