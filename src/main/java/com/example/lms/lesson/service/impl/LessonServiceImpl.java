package com.example.lms.lesson.service.impl;

import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.enums.LessonType;
import com.example.lms.lesson.mapper.LessonMapper;
import com.example.lms.lesson.model.ClassroomLesson;
import com.example.lms.lesson.model.Lesson;
import com.example.lms.lesson.model.VideoLesson;
import com.example.lms.lesson.repository.LessonRepository;
import com.example.lms.lesson.service.LessonService;
import com.example.lms.lesson.validator.LessonRequestValidator;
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

    private static final String LESSON_NOT_FOUND = "Lesson not found: ";
    private static final String COURSE_NOT_FOUND ="Course not found: ";
    private static final String UNSUPPORTED_LESSON_ENTITY="Unsupported lesson entity: ";

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final LessonMapper lessonMapper;
    private final LessonRequestValidator lessonRequestValidator;


    @Override
    @Transactional
    public LessonResponseDto create(UUID courseId, LessonRequestDto request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException(COURSE_NOT_FOUND + courseId));

        lessonRequestValidator.validateForCreate(request);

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

        if (existing instanceof ClassroomLesson classroomLesson) {
            lessonRequestValidator.validateForUpdateExpectedType(request, LessonType.CLASSROOM);

            classroomLesson.setLocation(request.getLocation());
            classroomLesson.setRoom(request.getRoom());
            classroomLesson.setCapacity(request.getCapacity());

        } else if (existing instanceof VideoLesson videoLesson) {
            lessonRequestValidator.validateForUpdateExpectedType(request, LessonType.VIDEO);

            videoLesson.setUrl(request.getUrl());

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
        LessonType type = lessonRequestValidator.requireAndParseType(request.getType());

        return switch (type) {
            case CLASSROOM -> ClassroomLesson.builder()
                    .location(request.getLocation())
                    .room(request.getRoom())
                    .capacity(request.getCapacity())
                    .build();
            case VIDEO -> VideoLesson.builder()
                    .url(request.getUrl())
                    .build();
        };
    }
}
