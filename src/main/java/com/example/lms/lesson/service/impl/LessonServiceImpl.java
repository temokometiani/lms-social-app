package com.example.lms.lesson.service.impl;

import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.mapper.LessonMapper;
import com.example.lms.lesson.model.ClassroomLesson;
import com.example.lms.lesson.model.Lesson;
import com.example.lms.lesson.model.VideoLesson;
import com.example.lms.lesson.repository.LessonRepository;
import com.example.lms.lesson.service.LessonService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LessonServiceImpl implements LessonService {

    private static final String TYPE_CLASSROOM = "CLASSROOM";
    private static final String TYPE_VIDEO = "VIDEO";
    private static final String LESSON_NOT_FOUND = "Lesson not found: ";
    private static final String COURSE_NOT_FOUND ="Course not found: ";
    private static final String UNSUPPORTED_LESSON_TYPE ="Unsupported lesson type: ";
    private static final String UNSUPPORTED_LESSON_ENTITY="Unsupported lesson entity: ";
    private static final String IS_REQUIRED = "is required: ";
    private static final String LESSON_TYPE_MISSMATCH = "Lesson type mismatch, expected :";

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final LessonMapper lessonMapper;

    @Override
    @Transactional
    public LessonResponseDto create(UUID courseId, LessonRequestDto request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException(COURSE_NOT_FOUND + courseId));

        Lesson lesson = buildLessonByType(request);
        lesson.setCourse(course);

        Lesson saved = lessonRepository.save(lesson);
        return lessonMapper.toDto(saved);
    }

    @Override
    public LessonResponseDto getById(UUID id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(LESSON_NOT_FOUND + id));
        return lessonMapper.toDto(lesson);
    }

    @Override
    public Page<LessonResponseDto> getAllByCourseId(UUID courseId, Pageable pageable) {
        if (!courseRepository.existsById(courseId)) {
            throw new EntityNotFoundException(COURSE_NOT_FOUND + courseId);
        }

        return lessonRepository
                .findAllByCourseId(courseId, pageable)
                .map(lessonMapper::toDto);
    }

    @Override
    @Transactional
    public LessonResponseDto updateById(UUID id, LessonRequestDto request) {
        Lesson existing = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(LESSON_NOT_FOUND + id));

        existing.setTitle(request.getTitle());
        existing.setDuration(request.getDuration());

        if (existing instanceof ClassroomLesson cl) {
            requireType(request, TYPE_CLASSROOM);
            cl.setLocation(requireString(request.getLocation(), "location"));
            cl.setRoom(requireString(request.getRoom(), "room"));
            cl.setCapacity(requireInt(request.getCapacity(), "capacity"));
        } else if (existing instanceof VideoLesson vl) {
            requireType(request, TYPE_VIDEO);
            vl.setUrl(requireString(request.getUrl(), "url"));
        } else {
            throw new IllegalStateException(UNSUPPORTED_LESSON_ENTITY + existing.getClass().getSimpleName());
        }

        Lesson saved = lessonRepository.save(existing);
        return lessonMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        if (!lessonRepository.existsById(id)) {
            throw new EntityNotFoundException(LESSON_NOT_FOUND + id);
        }
        lessonRepository.deleteById(id);
    }

    private Lesson buildLessonByType(LessonRequestDto request) {
        String type = normalizeType(request.getType());

        return switch (type) {
            case TYPE_CLASSROOM -> ClassroomLesson.builder()
                    .location(requireString(request.getLocation(), "location"))
                    .room(requireString(request.getRoom(), "room"))
                    .capacity(requireInt(request.getCapacity(), "capacity"))
                    .build();
            case TYPE_VIDEO -> VideoLesson.builder()
                    .url(requireString(request.getUrl(), "url"))
                    .build();
            default -> throw new IllegalArgumentException(UNSUPPORTED_LESSON_TYPE + request.getType());
        };
    }

    private void requireType(LessonRequestDto request, String expected) {
        String actual = normalizeType(request.getType());
        if (!expected.equals(actual)) {
            throw new IllegalArgumentException(LESSON_TYPE_MISSMATCH + expected + ", got: " + request.getType());
        }
    }

    private String normalizeType(String type) {
        return type == null ? "" : type.trim().toUpperCase();
    }

    private String requireString(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + IS_REQUIRED);
        return value;
    }

    private Integer requireInt(Integer value, String field) {
        if (value == null) throw new IllegalArgumentException(field + IS_REQUIRED);
        return value;
    }
}
