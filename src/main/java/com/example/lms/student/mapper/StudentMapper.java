package com.example.lms.student.mapper;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.model.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,imports = BigDecimal.class)
public interface StudentMapper {

    @Mapping(target = "coins", expression = "java(dto.getCoins() != null ? dto.getCoins() : BigDecimal.ZERO)")
    Student toEntity(StudentRequestDto dto);

    StudentResponseDto toResponseDto(Student entity);

    List<StudentResponseDto> toResponseDtos(List<Student> entities);
}
