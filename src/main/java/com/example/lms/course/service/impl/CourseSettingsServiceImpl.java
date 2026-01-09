//package com.example.lms.course.service.impl;
//
//
//import com.example.lms.course.dto.request.CourseSettingsRequestDto;
//import com.example.lms.course.dto.response.CourseSettingsResponseDto;
//import com.example.lms.course.mapper.CourseSettingsMapper;
//import com.example.lms.course.model.Course;
//import com.example.lms.course.model.CourseSettings;
//import com.example.lms.course.repository.CourseRepository;
//import com.example.lms.course.repository.CourseSettingsRepository;
//import com.example.lms.course.service.CourseSettingsService;
//import jakarta.persistence.EntityNotFoundException;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Transactional(readOnly = true)
//public class CourseSettingsServiceImpl implements CourseSettingsService {
//
//    private final CourseRepository courseRepository;
//    private final CourseSettingsRepository courseSettingsRepository;
//    private final CourseSettingsMapper courseSettingsMapper;
//
//    @Override
//    @Transactional
//    public CourseSettingsResponseDto upsert(UUID courseId, CourseSettingsRequestDto request) {
//        Course course = courseRepository.findById(courseId)
//                .orElseThrow(() -> new EntityNotFoundException("Course not found: " + courseId));
//
//        CourseSettings settings = courseSettingsRepository.findByCourseId(courseId);
//        if (settings == null) {
//            settings = CourseSettings.builder().build();
//            settings.setCourse(course);
//        }
//
//        courseSettingsMapper.toEntity (settings, request);
//
//        CourseSettings saved = courseSettingsRepository.save(settings);
//        return courseSettingsMapper.toDto(saved);
//    }
//
//    @Override
//    public CourseSettingsResponseDto getByCourseId(UUID courseId) {
//        CourseSettings settings = courseSettingsRepository.findByCourseId(courseId);
//        if (settings == null) {
//            throw new EntityNotFoundException("Course settings not found for course: " + courseId);
//        }
//        return courseSettingsMapper.toDto(settings);
//    }
//}
