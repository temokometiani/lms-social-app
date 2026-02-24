package com.example.lms.unit;

import com.example.lms.course.model.Course;
import com.example.lms.exception.AlreadyEnrolledException;
import com.example.lms.exception.InsufficientCoinsException;
import com.example.lms.student.model.Student;
import com.example.lms.student.repository.StudentCourseRepository;
import com.example.lms.student.validator.EnrollmentValidator;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnrollmentValidatorTest {

    private StudentCourseRepository studentCourseRepository;
    private EnrollmentValidator validator;

    @BeforeEach
    void setUp() {
        studentCourseRepository = mock(StudentCourseRepository.class);
        validator = new EnrollmentValidator(studentCourseRepository);
    }

    @Test
    void validateStudentExists_whenNull_throwsEntityNotFound() {
        UUID id = UUID.randomUUID();

        assertThatThrownBy(() -> validator.validateStudentExists(null, id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Student not found: " + id);
    }

    @Test
    void validateStudentExists_whenNotNull_doesNothing() {
        Student student = Student.builder().id(UUID.randomUUID()).build();
        validator.validateStudentExists(student, student.getId());
    }

    @Test
    void validateCourseExists_whenNull_throwsEntityNotFound() {
        UUID id = UUID.randomUUID();

        assertThatThrownBy(() -> validator.validateCourseExists(null, id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Course not found: " + id);
    }

    @Test
    void validateCourseExists_whenNotNull_doesNothing() {
        Course course = Course.builder().id(UUID.randomUUID()).build();
        validator.validateCourseExists(course, course.getId());
    }

    @Test
    void validateNotAlreadyEnrolled_whenRepoSaysExists_throwsAlreadyEnrolled() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        when(studentCourseRepository.existsByIdStudentIdAndIdCourseId(studentId, courseId))
                .thenReturn(true);

        assertThatThrownBy(() -> validator.validateNotAlreadyEnrolled(studentId, courseId))
                .isInstanceOf(AlreadyEnrolledException.class)
                .hasMessageContaining("Student already enrolled in course: " + courseId);

        verify(studentCourseRepository).existsByIdStudentIdAndIdCourseId(studentId, courseId);
        verifyNoMoreInteractions(studentCourseRepository);
    }

    @Test
    void validateNotAlreadyEnrolled_whenRepoSaysNotExists_doesNothing() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        when(studentCourseRepository.existsByIdStudentIdAndIdCourseId(studentId, courseId))
                .thenReturn(false);

        validator.validateNotAlreadyEnrolled(studentId, courseId);

        verify(studentCourseRepository).existsByIdStudentIdAndIdCourseId(studentId, courseId);
        verifyNoMoreInteractions(studentCourseRepository);
    }

    @Test
    void validateEnoughCoins_whenBalanceLessThanPrice_throwsInsufficientCoins() {
        Student student = Student.builder().coins(new BigDecimal("2.00")).build();
        Course course = Course.builder().price(new BigDecimal("3.00")).build();

        assertThatThrownBy(() -> validator.validateEnoughCoins(student, course))
                .isInstanceOf(InsufficientCoinsException.class)
                .hasMessageContaining("Insufficient coins")
                .hasMessageContaining("Balance=2.00")
                .hasMessageContaining("required=3.00");
    }

    @Test
    void validateEnoughCoins_whenBalanceEqualToPrice_doesNothing() {
        Student student = Student.builder().coins(new BigDecimal("3.00")).build();
        Course course = Course.builder().price(new BigDecimal("3.00")).build();

        validator.validateEnoughCoins(student, course);
    }

    @Test
    void validateEnoughCoins_whenBalanceGreaterThanPrice_doesNothing() {
        Student student = Student.builder().coins(new BigDecimal("10.00")).build();
        Course course = Course.builder().price(new BigDecimal("3.00")).build();

        validator.validateEnoughCoins(student, course);
    }

    @Test
    void validateEnoughCoins_whenNullCoinsAndNullPrice_treatedAsZero_noThrow() {
        Student student = Student.builder().coins(null).build();
        Course course = Course.builder().price(null).build();

        validator.validateEnoughCoins(student, course);
    }

    @Test
    void validateEnoughCoins_whenNullBalanceAndPricePositive_throws() {
        Student student = Student.builder().coins(null).build();
        Course course = Course.builder().price(new BigDecimal("1.00")).build();

        assertThatThrownBy(() -> validator.validateEnoughCoins(student, course))
                .isInstanceOf(InsufficientCoinsException.class);
    }
}