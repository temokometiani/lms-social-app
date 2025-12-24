package com.example.lms.student.mapper;


import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.model.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public Student toEntity(StudentRequestDto dto) {
        return Student.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .dateOfBirth(dto.getDateOfBirth())
                .coins(dto.getCoins() != null ? dto.getCoins() : 0.0)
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
}