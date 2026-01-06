package com.example.lms.unit;

import com.example.lms.course.dto.request.CourseSettingsRequestDto;
import com.example.lms.course.dto.response.CourseSettingsResponseDto;
import com.example.lms.course.mapper.CourseSettingsMapper;
import com.example.lms.course.model.Course;
import com.example.lms.course.model.CourseSettings;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.course.repository.CourseSettingsRepository;
import com.example.lms.course.service.impl.CourseSettingsServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mapstruct.factory.Mappers;

/**
 * Unit tests for CourseSettingsServiceImpl.
 *
 * Goal:
 *  - upsert behavior: create new settings if missing, update if exists
 *  - get behavior: throws if missing
 */
class CourseSettingsServiceImplTest {

    // Mocks (no DB)
    private CourseRepository courseRepository;
    private CourseSettingsRepository settingsRepository;

    // real mapper is fine (no dependencies)
    private CourseSettingsMapper mapper;


    // class under test
    private CourseSettingsServiceImpl service;


    @BeforeEach
    void setup() {
        courseRepository = mock(CourseRepository.class);
        settingsRepository = mock(CourseSettingsRepository.class);

        mapper = Mappers.getMapper(CourseSettingsMapper.class); // ✅

        service = new CourseSettingsServiceImpl(courseRepository, settingsRepository, mapper);
    }


    /**
     * Upsert when settings do NOT exist:
     * - repository.findByCourse_Id returns null
     * Expect:
     *  new CourseSettings created and saved, response reflects request data
     */
    @Test
    void upsert_whenSettingsMissing_createsNew() {
        UUID courseId = UUID.randomUUID();

        Course course = Course.builder().id(courseId).build();
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(settingsRepository.findByCourseId(courseId)).thenReturn(null);

        CourseSettingsRequestDto req = CourseSettingsRequestDto.builder()
                .isPublic(true)
                .startDate(LocalDateTime.now().plusDays(1))
                .endDate(LocalDateTime.now().plusDays(2))
                .build();

        // Save should return the same object (simulate JPA)
        when(settingsRepository.save(any(CourseSettings.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        CourseSettingsResponseDto res = service.upsert(courseId, req);

        assertThat(res.getCourseId()).isEqualTo(courseId);
        assertThat(res.getIsPublic()).isTrue();
        assertThat(res.getStartDate()).isEqualTo(req.getStartDate());
        assertThat(res.getEndDate()).isEqualTo(req.getEndDate());

        verify(settingsRepository, times(1)).save(any(CourseSettings.class));
    }

    /**
     * getByCourseId when missing:
     *  repository returns null
     * Expect:
     *  EntityNotFoundException
     */
    @Test
    void getByCourseId_whenMissing_throwsNotFound() {
        UUID courseId = UUID.randomUUID();
        when(settingsRepository.findByCourseId(courseId)).thenReturn(null);

        assertThatThrownBy(() -> service.getByCourseId(courseId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course settings not found");
    }

    /**
     * Upsert when course does not exist:
     *  courseRepository.findById returns empty
     * Expect:
     *  EntityNotFoundException
     */
    @Test
    void upsert_whenCourseMissing_throwsNotFound() {
        UUID courseId = UUID.randomUUID();
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.upsert(courseId, new CourseSettingsRequestDto()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");
    }
}
