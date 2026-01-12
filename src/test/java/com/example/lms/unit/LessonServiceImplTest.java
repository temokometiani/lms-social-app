package com.example.lms.unit;

import com.example.lms.lesson.dto.request.LessonRequestDto;
import com.example.lms.lesson.dto.response.LessonResponseDto;
import com.example.lms.lesson.mapper.LessonMapper;
import com.example.lms.course.model.Course;
import com.example.lms.lesson.model.Lesson;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.lesson.repository.LessonRepository;
import com.example.lms.lesson.service.impl.LessonServiceImpl;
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
        when(lessonMapper.toDto(saved)).thenReturn(dto);

        LessonResponseDto result = service.create(courseId, req);

        assertThat(result.getId()).isEqualTo(saved.getId());

        // Capture the Lesson passed to save() to verify course was set
        ArgumentCaptor<Lesson> captor = ArgumentCaptor.forClass(Lesson.class);
        verify(lessonRepository).save(captor.capture());

        Lesson toSave = captor.getValue();
        assertThat(toSave.getCourse()).isEqualTo(course);

        // Ensure request was applied by mapper
        verify(lessonMapper).updateFrom (toSave, req);
        verify(lessonMapper).toDto(saved);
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
        verify(lessonMapper, never()).updateFrom (any(), any());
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
        when(lessonMapper.toDto(lesson)).thenReturn(dto);

        LessonResponseDto result = service.getById(id);

        assertThat(result.getId()).isEqualTo(id);
        verify(lessonMapper).toDto(lesson);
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

        verify(lessonMapper, never()).toDto(any());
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

        when(lessonRepository.findAllByCourseId(courseId)).thenReturn(List.of(l1, l2));
        when(lessonMapper.toDto(l1)).thenReturn(LessonResponseDto.builder().id(l1.getId()).title("A").build());
        when(lessonMapper.toDto(l2)).thenReturn(LessonResponseDto.builder().id(l2.getId()).title("B").build());

        List<LessonResponseDto> result = service.getAllByCourseId(courseId);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(LessonResponseDto::getTitle).containsExactly("A", "B");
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

        verify(lessonMapper, never()).updateFrom (any(), any());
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
