package com.example.lms.Lesson.service.impl;

import com.example.lms.Lesson.dto.request.LessonRequestDto;
import com.example.lms.Lesson.dto.response.LessonResponseDto;
import com.example.lms.Lesson.mapper.LessonMapper;
import com.example.lms.course.model.Course;
import com.example.lms.Lesson.model.Lesson;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.Lesson.repository.LessonRepository;
import com.example.lms.Lesson.service.LessonService;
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

        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        lessonMapper.toEntities(lesson, request);

        Lesson savedLesson = lessonRepository.save(lesson);
        return lessonMapper.toDto(savedLesson);
    }

    @Override
    public LessonResponseDto getById(UUID id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + id));
        return lessonMapper.toDto(lesson);
    }

    @Override
    public List<LessonResponseDto> getAllByCourseId(UUID courseId) {
        return lessonRepository.findAllByCourseId(courseId)
                .stream()
                .map(lessonMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public LessonResponseDto update(UUID id, LessonRequestDto request) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + id));

        lessonMapper.toEntities (lesson, request);

        Lesson saved = lessonRepository.save(lesson);
        return lessonMapper.toDto(saved);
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

