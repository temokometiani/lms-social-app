package com.example.lms.unit;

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
import com.example.lms.lesson.service.impl.LessonServiceImpl;
import com.example.lms.lesson.validator.LessonRequestValidator;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LessonServiceImplTest {

    private LessonRepository lessonRepository;
    private CourseRepository courseRepository;
    private LessonMapper lessonMapper;
    private LessonRequestValidator lessonRequestValidator;

    private LessonServiceImpl service;

    @BeforeEach
    void setUp() {
        lessonRepository = mock(LessonRepository.class);
        courseRepository = mock(CourseRepository.class);
        lessonMapper = mock(LessonMapper.class);
        lessonRequestValidator = mock(LessonRequestValidator.class);

        service = new LessonServiceImpl(
                lessonRepository,
                courseRepository,
                lessonMapper,
                lessonRequestValidator
        );
    }

    @Test
    void create_whenCourseMissing_throws_andDoesNotValidateOrSave() {
        UUID courseId = UUID.randomUUID();
        LessonRequestDto req = LessonRequestDto.builder()
                .type("VIDEO")
                .title("Intro")
                .duration(10)
                .url("https://example.com/video")
                .build();

        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(courseId, req))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).findById(courseId);
        verifyNoInteractions(lessonRequestValidator);
        verify(lessonRepository, never()).save(any());
        verifyNoInteractions(lessonMapper);
    }

    @Test
    void create_videoLesson_success_validates_builds_saves_maps() {
        UUID courseId = UUID.randomUUID();
        Course course = new Course();

        LessonRequestDto req = LessonRequestDto.builder()
                .type("VIDEO")
                .title("Intro")
                .duration(10)
                .url("https://example.com/video")
                .build();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        doNothing().when(lessonRequestValidator).validateForCreate(req);
        when(lessonRequestValidator.requireAndParseType("VIDEO")).thenReturn(LessonType.VIDEO);

        when(lessonRepository.save(any(Lesson.class))).thenAnswer(inv -> inv.getArgument(0));

        LessonResponseDto dto = LessonResponseDto.builder().title("Intro").build();
        when(lessonMapper.toDto(any(Lesson.class))).thenReturn(dto);

        LessonResponseDto result = service.create(courseId, req);

        assertThat(result).isSameAs(dto);

        verify(lessonRequestValidator).validateForCreate(req);
        verify(lessonRequestValidator).requireAndParseType("VIDEO");
        verify(lessonRepository).save(argThat(lesson ->
                lesson instanceof VideoLesson
                        && ((VideoLesson) lesson).getUrl().equals("https://example.com/video")
                        && lesson.getCourse() == course
        ));
        verify(lessonMapper).toDto(any(Lesson.class));
    }

    @Test
    void updateById_whenUnsupportedLessonType_throws() {
        UUID id = UUID.randomUUID();

        Lesson unknown = mock(Lesson.class); // not ClassroomLesson or VideoLesson
        when(lessonRepository.findById(id)).thenReturn(Optional.of(unknown));

        LessonRequestDto req = LessonRequestDto.builder()
                .type("VIDEO")
                .title("t")
                .duration(1)
                .url("u")
                .build();

        assertThatThrownBy(() -> service.updateById(id, req))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unsupported lesson entity");
    }

    @Test
    void getById_whenMissing_throws() {
        UUID lessonId = UUID.randomUUID();

        when(lessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(lessonId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Lesson not found");

        verify(lessonRepository).findById(lessonId);
        verifyNoInteractions(lessonMapper);
    }

    @Test
    void getById_success_mapsDto() {
        UUID lessonId = UUID.randomUUID();
        Lesson lesson = mock(Lesson.class); // abstract-safe

        LessonResponseDto dto = LessonResponseDto.builder().title("L1").build();

        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(lessonMapper.toDto(lesson)).thenReturn(dto);

        LessonResponseDto result = service.getById(lessonId);

        assertThat(result).isSameAs(dto);

        verify(lessonRepository).findById(lessonId);
        verify(lessonMapper).toDto(lesson);
    }

    @Test
    void getAllByCourseId_whenCourseMissing_throws() {
        UUID courseId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        when(courseRepository.existsById(courseId)).thenReturn(false);

        assertThatThrownBy(() -> service.getAllByCourseId(courseId, pageable))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository).existsById(courseId);
        verifyNoInteractions(lessonRepository, lessonMapper);
    }

    @Test
    void getAllByCourseId_returnsPageMappedDtos() {
        UUID courseId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 2);

        Lesson l1 = mock(Lesson.class);
        Lesson l2 = mock(Lesson.class);

        Page<Lesson> lessonPage = new PageImpl<>(List.of(l1, l2), pageable, 2);

        LessonResponseDto d1 = LessonResponseDto.builder().title("L1").build();
        LessonResponseDto d2 = LessonResponseDto.builder().title("L2").build();

        when(courseRepository.existsById(courseId)).thenReturn(true);
        when(lessonRepository.findAllByCourseId(courseId, pageable)).thenReturn(lessonPage);
        when(lessonMapper.toDto(l1)).thenReturn(d1);
        when(lessonMapper.toDto(l2)).thenReturn(d2);

        Page<LessonResponseDto> result = service.getAllByCourseId(courseId, pageable);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).containsExactly(d1, d2);

        verify(courseRepository).existsById(courseId);
        verify(lessonRepository).findAllByCourseId(courseId, pageable);
        verify(lessonMapper).toDto(l1);
        verify(lessonMapper).toDto(l2);
    }

    @Test
    void deleteById_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Lesson not found");

        verify(lessonRepository).existsById(id);
        verify(lessonRepository, never()).deleteById(any());
    }

    @Test
    void deleteById_whenExists_deletes() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.existsById(id)).thenReturn(true);

        service.deleteById(id);

        verify(lessonRepository).existsById(id);
        verify(lessonRepository).deleteById(id);
    }

    @Test
    void updateById_classroomLesson_success_validatesAndUpdatesFields() {
        UUID id = UUID.randomUUID();

        ClassroomLesson classroomLesson = ClassroomLesson.builder()
                .location("Old")
                .room("101")
                .capacity(10)
                .build();

        LessonRequestDto req = LessonRequestDto.builder()
                .type("CLASSROOM")
                .title("New title")
                .duration(20)
                .location("New location")
                .room("202")
                .capacity(30)
                .build();

        when(lessonRepository.findById(id)).thenReturn(Optional.of(classroomLesson));
        doNothing().when(lessonRequestValidator).validateForUpdateExpectedType(req, LessonType.CLASSROOM);

        when(lessonRepository.save(any(Lesson.class))).thenAnswer(inv -> inv.getArgument(0));

        LessonResponseDto dto = LessonResponseDto.builder().title("New title").build();
        when(lessonMapper.toDto(classroomLesson)).thenReturn(dto);

        LessonResponseDto result = service.updateById(id, req);

        assertThat(result).isSameAs(dto);
        assertThat(classroomLesson.getLocation()).isEqualTo("New location");
        assertThat(classroomLesson.getRoom()).isEqualTo("202");
        assertThat(classroomLesson.getCapacity()).isEqualTo(30);

        verify(lessonRequestValidator).validateForUpdateExpectedType(req, LessonType.CLASSROOM);
        verify(lessonRepository).save(classroomLesson);
        verify(lessonMapper).toDto(classroomLesson);
    }

    @Test
    void updateById_videoLesson_success_validatesAndUpdatesFields() {
        UUID id = UUID.randomUUID();

        VideoLesson videoLesson = VideoLesson.builder()
                .url("old-url")
                .build();

        LessonRequestDto req = LessonRequestDto.builder()
                .type("VIDEO")
                .title("New title")
                .duration(20)
                .url("new-url")
                .build();

        when(lessonRepository.findById(id)).thenReturn(Optional.of(videoLesson));
        doNothing().when(lessonRequestValidator).validateForUpdateExpectedType(req, LessonType.VIDEO);

        when(lessonRepository.save(any(Lesson.class))).thenAnswer(inv -> inv.getArgument(0));

        LessonResponseDto dto = LessonResponseDto.builder().title("New title").build();
        when(lessonMapper.toDto(videoLesson)).thenReturn(dto);

        LessonResponseDto result = service.updateById(id, req);

        assertThat(result).isSameAs(dto);
        assertThat(videoLesson.getUrl()).isEqualTo("new-url");

        verify(lessonRequestValidator).validateForUpdateExpectedType(req, LessonType.VIDEO);
        verify(lessonRepository).save(videoLesson);
        verify(lessonMapper).toDto(videoLesson);
    }
}