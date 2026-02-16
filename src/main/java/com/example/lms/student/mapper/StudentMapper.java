package com.example.lms.student.mapper;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.model.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.util.List;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;


@Mapper(componentModel = SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE,imports = BigDecimal.class)
public interface StudentMapper {

    @Mapping(target = "coins", expression = "java(dto.getCoins() != null ? dto.getCoins() : BigDecimal.ZERO)")
    @Mapping(
            target = "locale",
            expression = "java(dto.getLocale() == null || dto.getLocale().isBlank() ? \"en\" : dto.getLocale())"
    )
    Student toEntity(StudentRequestDto dto);

    StudentResponseDto toDto(Student entity);

    List<StudentResponseDto> toDtos(List<Student> entities);
}
