package com.example.lms.lesson.service.impl;

import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.mapper.LessonMapper;
import com.example.lms.course.model.Course;
import com.example.lms.lesson.model.Lesson;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.lesson.repository.LessonRepository;
import com.example.lms.lesson.service.LessonService;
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
        lessonMapper.updateFrom(lesson, request);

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

        // validate course exists first
        courseRepository.existsById(courseId);
        if (!courseRepository.existsById(courseId)) {
            throw new EntityNotFoundException("Course not found: " + courseId);
        }

        return lessonRepository.findAllByCourseId(courseId)
                .stream()
                .map(lessonMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public LessonResponseDto updateById(UUID id, LessonRequestDto request) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + id));

        lessonMapper.updateFrom (lesson, request);

        Lesson savedLesson = lessonRepository.save(lesson);
        return lessonMapper.toDto(savedLesson);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        if (!lessonRepository.existsById(id)) {
            throw new EntityNotFoundException("Lesson not found: " + id);
        }
        lessonRepository.deleteById(id);
    }
}

