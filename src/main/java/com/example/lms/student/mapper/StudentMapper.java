package com.example.lms.student.mapper;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.model.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.util.Optional;


import static org.mapstruct.MappingConstants.ComponentModel.SPRING;
@Mapper(componentModel = SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StudentMapper {

    String DEFAULT_LOCALE = "en";

    @Mapping(target = "locale", source = "locale", qualifiedByName = "normalizeLocale")
    @Mapping(target = "coins", source = "coins")
    Student toEntity(StudentRequestDto dto);

    StudentResponseDto toDto(Student entity);

    @Named("normalizeLocale")
    default String mapLocale(String locale) {
        return Optional.ofNullable(locale)
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .map(String::toLowerCase)
                .orElse(DEFAULT_LOCALE);
    }


    default BigDecimal mapCoins(BigDecimal coins) {
        return Optional.ofNullable(coins)
                .orElse(BigDecimal.ZERO);
    }}