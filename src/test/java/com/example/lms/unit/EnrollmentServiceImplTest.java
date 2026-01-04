package com.example.lms.unit;

import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.exception.AlreadyEnrolledException;
import com.example.lms.exception.InsufficientCoinsException;
import com.example.lms.student.dto.request.EnrollmentRequestDto;
import com.example.lms.student.dto.response.EnrollmentResponseDto;
import com.example.lms.student.model.Student;
import com.example.lms.student.model.StudentCourse;
import com.example.lms.student.repository.StudentCourseRepository;
import com.example.lms.student.repository.StudentRepository;
import com.example.lms.student.service.impl.EnrollmentServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EnrollmentServiceImpl.
 *
 * We test business rules ONLY (no Spring context, no DB):
 * - locking reads (findByIdForUpdate)
 * - sufficient balance check
 * - already-enrolled check
 * - balance decrease + course coinsPaid increase
 * - join table row saved
 */
class EnrollmentServiceImplTest {

    private StudentRepository studentRepository;
    private CourseRepository courseRepository;
    private StudentCourseRepository studentCourseRepository;

    private EnrollmentServiceImpl service;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        courseRepository = mock(CourseRepository.class);
        studentCourseRepository = mock(StudentCourseRepository.class);

        service = new EnrollmentServiceImpl(studentRepository, courseRepository, studentCourseRepository);
    }

    /**
     * path:
     * student exists (locked)
     * course exists (locked)
     * not already enrolled
     * student has enough coins
     *
     * Expect:
     * student coins decreased by course price
     * course coinsPaid increased by course price
     * join table row saved
     * response filled
     */
    @Test
    void enrollAndPay_success_decreasesStudentCoins_increasesCourseCoinsPaid_andCreatesJoinRow() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        Student student = Student.builder()
                .id(studentId)
                .firstName("John")
                .lastName("Doe")
                .coins(new BigDecimal("10.00"))
                .build();

        Course course = Course.builder()
                .id(courseId)
                .title("DPT")
                .price(new BigDecimal("5.00"))
                .coinsPaid(new BigDecimal("0.00"))
                .build();

        // IMPORTANT: service uses locking methods, so mock those
        when(studentRepository.findByIdForUpdate(studentId)).thenReturn(student);
        when(courseRepository.findByIdForUpdate(courseId)).thenReturn(course);
        when(studentCourseRepository.existsByIdStudentIdAndIdCourseId(studentId, courseId)).thenReturn(false);

        EnrollmentRequestDto req = EnrollmentRequestDto.builder()
                .studentId(studentId)
                .courseId(courseId)
                .build();

        EnrollmentResponseDto res = service.enrollAndPay(req);

        // Balances changed
        assertThat(student.getCoins()).isEqualByComparingTo("5.00");
        assertThat(course.getCoinsPaid()).isEqualByComparingTo("5.00");

        // Join row saved
        ArgumentCaptor<StudentCourse> captor = ArgumentCaptor.forClass(StudentCourse.class);
        verify(studentCourseRepository).save(captor.capture());

        StudentCourse saved = captor.getValue();
        assertThat(saved.getStudent().getId()).isEqualTo(studentId);
        assertThat(saved.getCourse().getId()).isEqualTo(courseId);

        // Response sanity checks
        assertThat(res.getStudentId()).isEqualTo(studentId);
        assertThat(res.getCourseId()).isEqualTo(courseId);
        assertThat(res.getStudentName()).isEqualTo("John Doe");
        assertThat(res.getCourseTitle()).isEqualTo("DPT");
        assertThat(res.getEnrolledAt()).isNotNull();
    }

    /**
     * Student locked read returns null ,student not found.
     */
    @Test
    void enrollAndPay_studentNotFound_throwsEntityNotFound() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        when(studentRepository.findByIdForUpdate(studentId)).thenReturn(null);

        EnrollmentRequestDto req = EnrollmentRequestDto.builder()
                .studentId(studentId)
                .courseId(courseId)
                .build();

        assertThatThrownBy(() -> service.enrollAndPay(req))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Student not found");

        verifyNoInteractions(courseRepository);
        verify(studentCourseRepository, never()).save(any());
    }

    /**
     * Course locked read returns null , course not found.
     */
    @Test
    void enrollAndPay_courseNotFound_throwsEntityNotFound() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        Student student = Student.builder()
                .id(studentId)
                .coins(new BigDecimal("10.00"))
                .build();

        when(studentRepository.findByIdForUpdate(studentId)).thenReturn(student);
        when(courseRepository.findByIdForUpdate(courseId)).thenReturn(null);

        EnrollmentRequestDto req = EnrollmentRequestDto.builder()
                .studentId(studentId)
                .courseId(courseId)
                .build();

        assertThatThrownBy(() -> service.enrollAndPay(req))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found");

        verify(studentCourseRepository, never()).save(any());
    }

    /**
     * Already enrolled ,/ conflict / , must not save again and change balances.
     */
    @Test
    void enrollAndPay_alreadyEnrolled_throwsAlreadyEnrolledException() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        Student student = Student.builder()
                .id(studentId)
                .coins(new BigDecimal("10.00"))
                .build();

        Course course = Course.builder()
                .id(courseId)
                .price(new BigDecimal("5.00"))
                .coinsPaid(new BigDecimal("0.00"))
                .build();

        when(studentRepository.findByIdForUpdate(studentId)).thenReturn(student);
        when(courseRepository.findByIdForUpdate(courseId)).thenReturn(course);
        when(studentCourseRepository.existsByIdStudentIdAndIdCourseId(studentId, courseId)).thenReturn(true);

        EnrollmentRequestDto req = EnrollmentRequestDto.builder()
                .studentId(studentId)
                .courseId(courseId)
                .build();

        assertThatThrownBy(() -> service.enrollAndPay(req))
                .isInstanceOf(AlreadyEnrolledException.class);

        // no join save, no balance updates
        verify(studentCourseRepository, never()).save(any());
        assertThat(student.getCoins()).isEqualByComparingTo("10.00");
        assertThat(course.getCoinsPaid()).isEqualByComparingTo("0.00");
    }

    /**
     * Insufficient coins => must throw and NOT save.
     */
    @Test
    void enrollAndPay_insufficientCoins_throwsInsufficientCoinsException_andDoesNotSave() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        Student student = Student.builder()
                .id(studentId)
                .coins(new BigDecimal("2.00"))
                .build();

        Course course = Course.builder()
                .id(courseId)
                .price(new BigDecimal("5.00"))
                .coinsPaid(new BigDecimal("0.00"))
                .build();

        when(studentRepository.findByIdForUpdate(studentId)).thenReturn(student);
        when(courseRepository.findByIdForUpdate(courseId)).thenReturn(course);
        when(studentCourseRepository.existsByIdStudentIdAndIdCourseId(studentId, courseId)).thenReturn(false);

        EnrollmentRequestDto req = EnrollmentRequestDto.builder()
                .studentId(studentId)
                .courseId(courseId)
                .build();

        assertThatThrownBy(() -> service.enrollAndPay(req))
                .isInstanceOf(InsufficientCoinsException.class);

        verify(studentCourseRepository, never()).save(any());
        assertThat(student.getCoins()).isEqualByComparingTo("2.00");
        assertThat(course.getCoinsPaid()).isEqualByComparingTo("0.00");
    }

    /**
     * Null student coins => defaults to 0.
     * If price > 0 => must fail with InsufficientCoinsException.
     */
    @Test
    void enrollAndPay_nullStudentCoins_defaultsToZero_andFailsIfPricePositive() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        Student student = Student.builder()
                .id(studentId)
                .coins(null)
                .build();

        Course course = Course.builder()
                .id(courseId)
                .price(new BigDecimal("1.00"))
                .coinsPaid(new BigDecimal("0.00"))
                .build();

        when(studentRepository.findByIdForUpdate(studentId)).thenReturn(student);
        when(courseRepository.findByIdForUpdate(courseId)).thenReturn(course);
        when(studentCourseRepository.existsByIdStudentIdAndIdCourseId(studentId, courseId)).thenReturn(false);

        EnrollmentRequestDto req = EnrollmentRequestDto.builder()
                .studentId(studentId)
                .courseId(courseId)
                .build();

        assertThatThrownBy(() -> service.enrollAndPay(req))
                .isInstanceOf(InsufficientCoinsException.class);

        verify(studentCourseRepository, never()).save(any());
    }
}
