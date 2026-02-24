package com.example.lms.course.service.impl;

import com.example.lms.course.dto.request.CourseRequestDto;
import com.example.lms.course.dto.response.CourseResponseDto;
import com.example.lms.course.mapper.CourseMapper;
import com.example.lms.course.model.Course;
import com.example.lms.course.model.CourseSettings;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.course.repository.CourseSettingsRepository;
import com.example.lms.course.service.CourseService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;
    private final CourseSettingsRepository courseSettingsRepository;

    private static final int UPCOMING_WINDOW_DAYS = 1;
    private static final String COURSE_NOT_FOUND = "Course not found :";

    @Override
    public List<Course> getUpcomingCourses() {
        LocalDate tomorrow = LocalDate.now().plusDays(UPCOMING_WINDOW_DAYS);

        LocalDateTime from = tomorrow.atStartOfDay();
        LocalDateTime to = tomorrow.plusDays(UPCOMING_WINDOW_DAYS).atStartOfDay();

        return courseRepository.findAllBySettingsStartDateBetween(from, to);
    }

    @Override
    @Transactional
    public CourseResponseDto create(CourseRequestDto request) {

        Course course = courseMapper.toEntity(request);
        Course savedCourse = courseRepository.save(course);

        CourseSettings settings = new CourseSettings();
        settings.setCourse(savedCourse);
        settings.setStartDate(request.getStartDate());
        settings.setEndDate(request.getEndDate());
        settings.setIsPublic(request.getIsPublic());

        CourseSettings savedSettings = courseSettingsRepository.save(settings);

        savedCourse.setSettings(savedSettings);

        return courseMapper.toDto(savedCourse);
    }

    @Override
    public CourseResponseDto getById(UUID id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(COURSE_NOT_FOUND + id));
        return courseMapper.toDto(course);
    }

    @Override
    public Page<CourseResponseDto> getAll(Pageable pageable) {
        return courseRepository.findAll(pageable).map(courseMapper::toDto);
    }

    @Override
    @Transactional
    public CourseResponseDto updateById(UUID id, CourseRequestDto request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(COURSE_NOT_FOUND + id));

        courseMapper.updateEntity(course, request);

        CourseSettings settings = courseSettingsRepository.findByCourseId(id);
        if (settings == null) {
            settings = new CourseSettings();
            settings.setCourse(course);
        }

        settings.setStartDate(request.getStartDate());
        settings.setEndDate(request.getEndDate());
        settings.setIsPublic(request.getIsPublic());

        CourseSettings savedSettings = courseSettingsRepository.save(settings);
        course.setSettings(savedSettings);

        Course saved = courseRepository.save(course);

        return courseMapper.toDto(saved);
    }


    @Override
    @Transactional
    public void deleteById(UUID id) {
        if (!courseRepository.existsById(id)) {
            throw new EntityNotFoundException(COURSE_NOT_FOUND + id);
        }
        courseRepository.deleteById(id);
    }


}
