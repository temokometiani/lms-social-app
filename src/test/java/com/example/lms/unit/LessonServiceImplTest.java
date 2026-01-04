package com.example.lms.unit;

import com.example.lms.course.dto.request.LessonRequestDto;
import com.example.lms.course.dto.response.LessonResponseDto;
import com.example.lms.course.mapper.LessonMapper;
import com.example.lms.course.model.Course;
import com.example.lms.course.model.Lesson;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.course.repository.LessonRepository;
import com.example.lms.course.service.impl.LessonServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for LessonServiceImpl
 * Key points:
 *  create() depends on Course existence
 *  mapper.applyToEntity is used to fill Lesson fields
 *  update() does NOT call save(), relies on JPA dirty checking (so unit test verifies mapper call + returned dto)
 */
class LessonServiceImplTest {

    private LessonRepository lessonRepository;
    private CourseRepository courseRepository;
    private LessonMapper lessonMapper;

    private LessonServiceImpl service;

    @BeforeEach
    void setUp() {
        lessonRepository = mock(LessonRepository.class);
        courseRepository = mock(CourseRepository.class);
        lessonMapper = mock(LessonMapper.class);

        service = new LessonServiceImpl(lessonRepository, courseRepository, lessonMapper);
    }

    /**
     * create():
     *  course exists
     *  service creates empty lesson, sets course
     *  mapper.applyToEntity fills lesson fields from request
     *  repository saves
     *  mapper converts saved to dto
     */
    @Test
    void create_whenCourseExists_savesLessonAndReturnsDto() {
        UUID courseId = UUID.randomUUID();

        Course course = Course.builder().id(courseId).title("Course").build();

        LessonRequestDto req = LessonRequestDto.builder()
                .title("Intro")
                .build();

        Lesson saved = Lesson.builder()
                .id(UUID.randomUUID())
                .course(course)
                .build();

        LessonResponseDto dto = LessonResponseDto.builder()
                .id(saved.getId())
                .title("Intro")
                .build();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(saved);
        when(lessonMapper.toResponseDto(saved)).thenReturn(dto);

        LessonResponseDto result = service.create(courseId, req);

        assertThat(result.getId()).isEqualTo(saved.getId());

        // Capture the Lesson passed to save() to verify course was set
        ArgumentCaptor<Lesson> captor = ArgumentCaptor.forClass(Lesson.class);
        verify(lessonRepository).save(captor.capture());

        Lesson toSave = captor.getValue();
        assertThat(toSave.getCourse()).isEqualTo(course);

        // Ensure request was applied by mapper
        verify(lessonMapper).applyToEntity(toSave, req);
        verify(lessonMapper).toResponseDto(saved);
    }

    /**
     * create():
     * course missing ,EntityNotFoundException
     * must not save lesson
     */
    @Test
    void create_whenCourseMissing_throws_andDoesNotSave() {
        UUID courseId = UUID.randomUUID();

        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(courseId, LessonRequestDto.builder().build()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(lessonRepository, never()).save(any());
        verify(lessonMapper, never()).applyToEntity(any(), any());
    }

    /**
     * getById():
     *  exists , returns dto
     */
    @Test
    void getById_whenExists_returnsDto() {
        UUID id = UUID.randomUUID();
        Lesson lesson = Lesson.builder().id(id).build();
        LessonResponseDto dto = LessonResponseDto.builder().id(id).build();

        when(lessonRepository.findById(id)).thenReturn(Optional.of(lesson));
        when(lessonMapper.toResponseDto(lesson)).thenReturn(dto);

        LessonResponseDto result = service.getById(id);

        assertThat(result.getId()).isEqualTo(id);
        verify(lessonMapper).toResponseDto(lesson);
    }

    /**
     * getById():
     *  missing , EntityNotFoundException
     */
    @Test
    void getById_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Lesson not found");

        verify(lessonMapper, never()).toResponseDto(any());
    }

    /**
     * getByCourseId():
     *  repository returns list
     *  service maps each entity to dto
     */
    @Test
    void getByCourseId_returnsMappedDtos() {
        UUID courseId = UUID.randomUUID();
        Lesson l1 = Lesson.builder().id(UUID.randomUUID()).build();
        Lesson l2 = Lesson.builder().id(UUID.randomUUID()).build();

        when(lessonRepository.findByCourse_Id(courseId)).thenReturn(List.of(l1, l2));
        when(lessonMapper.toResponseDto(l1)).thenReturn(LessonResponseDto.builder().id(l1.getId()).title("A").build());
        when(lessonMapper.toResponseDto(l2)).thenReturn(LessonResponseDto.builder().id(l2.getId()).title("B").build());

        List<LessonResponseDto> result = service.getByCourseId(courseId);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(LessonResponseDto::getTitle).containsExactly("A", "B");
    }

    /**
     * update():
     *  lesson exists
     *  mapper.applyToEntity called
     *  returns mapped dto
     *
     * Note: service does not call save() (dirty checking in JPA),unit test verifies behavior by checking mapper calls and return value.
     */
    @Test
    void update_whenExists_appliesRequestAndReturnsDto() {
        UUID id = UUID.randomUUID();
        Lesson existing = Lesson.builder().id(id).build();

        LessonRequestDto req = LessonRequestDto.builder()
                .title("Updated")
                .build();

        when(lessonRepository.findById(id)).thenReturn(Optional.of(existing));
        when(lessonMapper.toResponseDto(existing)).thenReturn(LessonResponseDto.builder().id(id).title("Updated").build());

        LessonResponseDto result = service.update(id, req);

        assertThat(result.getTitle()).isEqualTo("Updated");
        verify(lessonMapper).applyToEntity(existing, req);

        // ensure save() is not called (your code doesn't call it)
        verify(lessonRepository, never()).save(any());
    }

    /**
     * update():
     *  missing , EntityNotFoundException
     */
    @Test
    void update_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, LessonRequestDto.builder().build()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Lesson not found");

        verify(lessonMapper, never()).applyToEntity(any(), any());
    }

    /**
     * delete():
     *  exists , deleteById called
     */
    @Test
    void delete_whenExists_deletes() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.existsById(id)).thenReturn(true);

        service.delete(id);

        verify(lessonRepository).deleteById(id);
    }

    /**
     * delete():
     *  missing , EntityNotFoundException
     */
    @Test
    void delete_whenMissing_throws() {
        UUID id = UUID.randomUUID();
        when(lessonRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Lesson not found");

        verify(lessonRepository, never()).deleteById(any());
    }
}
