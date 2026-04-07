package com.example.lms.unit;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.mapper.StudentMapper;
import com.example.lms.student.model.Student;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class StudentMapperTest {

    private final StudentMapper mapper = Mappers.getMapper(StudentMapper.class);

    @Test
    void toEntity_mapsAndNormalizesLocale() {
        StudentRequestDto dto = StudentRequestDto.builder()
                .firstName("A")
                .lastName("B")
                .email("a@a.com")
                .locale("  KA  ")
                .coins(new BigDecimal("10.00"))
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .build();

        Student entity = mapper.toEntity(dto);

        assertThat(entity.getEmail()).isEqualTo("a@a.com");
        assertThat(entity.getLocale()).isEqualTo("ka"); // normalized
        assertThat(entity.getCoins()).isEqualTo(new BigDecimal("10.00"));
    }

    @Test
    void toEntity_whenLocaleNull_defaultsToEn() {
        StudentRequestDto dto = StudentRequestDto.builder()
                .email("a@a.com")
                .locale(null)
                .build();

        Student entity = mapper.toEntity(dto);

        assertThat(entity.getLocale()).isEqualTo("en");
    }

    @Test
    void mapLocale_blank_returnsDefault() {
        assertThat(mapper.mapLocale("   ")).isEqualTo("en");
    }

    @Test
    void mapCoins_null_returnsZero() {
        assertThat(mapper.mapCoins(null)).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void toDto_mapsFields() {
        UUID id = UUID.randomUUID();

        Student entity = Student.builder()
                .id(id)
                .email("x@x.com")
                .locale("en")
                .build();

        StudentResponseDto dto = mapper.toDto(entity);

        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getEmail()).isEqualTo("x@x.com");
    }
}