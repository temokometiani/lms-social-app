package com.example.lms.student.mapper;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.model.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import static java.util.Objects.isNull;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;
@Mapper(componentModel = SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StudentMapper {

    String DEFAULT_LOCALE = "en";

    @Mapping(target = "coins", source = "coins")
    @Mapping(target = "locale", source = "locale", qualifiedByName = "normalizeLocale")
    Student toEntity(StudentRequestDto dto);

    StudentResponseDto toDto(Student entity);

    @Named("normalizeLocale")
    default String mapLocale(String locale) {
        if (isNull(locale) || locale.isBlank()) {
            return DEFAULT_LOCALE;
        }
        return locale.trim().toLowerCase();
    }

    default BigDecimal mapCoins(BigDecimal coins) {
        return isNull(coins) ? coins : BigDecimal.ZERO;
    }
}