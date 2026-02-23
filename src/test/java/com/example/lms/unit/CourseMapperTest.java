package com.example.lms.unit;

import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.mapper.CourseMapper;
import com.example.lms.course.model.Course;
import com.example.lms.course.model.CourseSettings;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CourseMapperTest {

    private final CourseMapper mapper = Mappers.getMapper(CourseMapper.class);

    @Test
    void toEntity_ignoresIdAndSettings() {
        CourseRequestDto dto = CourseRequestDto.builder()
                .title("Java")
                .description("Desc")
                .price(new BigDecimal("10"))
                .coinsPaid(new BigDecimal("0"))
                .build();

        Course entity = mapper.toEntity(dto);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getSettings()).isNull();
        assertThat(entity.getTitle()).isEqualTo("Java");
    }

    @Test
    void toDto_mapsSettingsFields() {
        UUID id = UUID.randomUUID();

        CourseSettings settings = CourseSettings.builder()
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusDays(10))
                .isPublic(true)
                .build();

        Course course = Course.builder()
                .id(id)
                .title("Java")
                .settings(settings)
                .build();

        CourseResponseDto dto = mapper.toDto(course);

        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getStartDate()).isEqualTo(settings.getStartDate());
        assertThat(dto.getEndDate()).isEqualTo(settings.getEndDate());
        assertThat(dto.getIsPublic()).isTrue();
    }

    @Test
    void toDtos_mapsList() {
        Course c1 = Course.builder().id(UUID.randomUUID()).title("A").build();
        Course c2 = Course.builder().id(UUID.randomUUID()).title("B").build();

        List<CourseResponseDto> result = mapper.toDtos(List.of(c1, c2));

        assertThat(result).hasSize(2);
    }

    @Test
    void updateEntity_updatesFields() {
        Course entity = Course.builder().title("Old").build();

        CourseRequestDto dto = CourseRequestDto.builder()
                .title("New")
                .description("NewDesc")
                .price(new BigDecimal("99"))
                .coinsPaid(new BigDecimal("1"))
                .build();

        mapper.updateEntity(entity, dto);

        assertThat(entity.getTitle()).isEqualTo("New");
        assertThat(entity.getDescription()).isEqualTo("NewDesc");
    }
}