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


    @Override
    public List<Course> getUpcomingCourses() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        LocalDateTime from = tomorrow.atStartOfDay();
        LocalDateTime to = tomorrow.plusDays(1).atStartOfDay();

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
        Course entity = courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course not found: " + id));
        return courseMapper.toDto(entity);
    }

    @Override
    public List<CourseResponseDto> getAll() {
        return courseMapper.toDtos(courseRepository.findAll());

    }

    @Override
    @Transactional
    public CourseResponseDto update(UUID id, CourseRequestDto request) {
        Course entity = courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course not found: " + id));

        courseMapper.updateEntity(entity, request);

        CourseSettings settings = courseSettingsRepository.findByCourseId(id);
        if (settings == null) {
            settings = new CourseSettings();
            settings.setCourse(entity);
        }

        settings.setStartDate(request.getStartDate());
        settings.setEndDate(request.getEndDate());
        settings.setIsPublic(request.getIsPublic());

        CourseSettings savedSettings = courseSettingsRepository.save(settings);
        entity.setSettings(savedSettings);

        Course saved = courseRepository.save(entity);

        return courseMapper.toDto(saved);
    }


    public List<Course> findCoursesStartingBetween(LocalDateTime from, LocalDateTime to) {
        return courseRepository.findAllBySettingsStartDateBetween(from, to);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!courseRepository.existsById(id)) {
            throw new EntityNotFoundException("Course not found: " + id);
        }
        courseRepository.deleteById(id);
    }


}
