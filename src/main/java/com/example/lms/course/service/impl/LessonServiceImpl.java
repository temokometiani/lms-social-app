package com.example.lms.course.service.impl;

import com.example.lms.course.dto.request.LessonRequestDto;
import com.example.lms.course.dto.response.LessonResponseDto;
import com.example.lms.course.mapper.LessonMapper;
import com.example.lms.course.model.Course;
import com.example.lms.course.model.Lesson;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.course.repository.LessonRepository;
import com.example.lms.course.service.in.LessonService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final LessonMapper lessonMapper;

    @Override
    @Transactional
    public LessonResponseDto create(UUID courseId, LessonRequestDto request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course not found: " + courseId));

        Lesson lesson = Lesson.builder().build();
        lesson.setCourse(course);
        lessonMapper.applyToEntity(lesson, request);

        Lesson saved = lessonRepository.save(lesson);
        return lessonMapper.toResponseDto(saved);
    }

    @Override
    public LessonResponseDto getById(UUID id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + id));
        return lessonMapper.toResponseDto(lesson);
    }

    @Override
    public List<LessonResponseDto> getByCourseId(UUID courseId) {
        return lessonRepository.findByCourse_Id(courseId)
                .stream()
                .map(lessonMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public LessonResponseDto update(UUID id, LessonRequestDto request) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + id));

        // optional: allow changing course via request.getCourseId()
        lessonMapper.applyToEntity(lesson, request);

        return lessonMapper.toResponseDto(lesson);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!lessonRepository.existsById(id)) {
            throw new EntityNotFoundException("Lesson not found: " + id);
        }
        lessonRepository.deleteById(id);
    }
}

