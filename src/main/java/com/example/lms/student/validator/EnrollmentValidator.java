package com.example.lms.student.validator;

import com.example.lms.course.model.Course;
import com.example.lms.exception.AlreadyEnrolledException;
import com.example.lms.exception.InsufficientCoinsException;
import com.example.lms.student.model.Student;
import com.example.lms.student.repository.StudentCourseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

import static java.util.Objects.isNull;

@Component
@RequiredArgsConstructor
public class EnrollmentValidator {

    private final StudentCourseRepository studentCourseRepository;

    public void validateStudentExists(Student student, UUID studentId) {
        if (isNull(student)) {
            throw new EntityNotFoundException("Student not found: " + studentId);
        }
    }

    public void validateCourseExists(Course course, UUID courseId) {
        if (isNull(course)) {
            throw new EntityNotFoundException("Course not found: " + courseId);
        }
    }

    public void validateNotAlreadyEnrolled(UUID studentId, UUID courseId) {
        if (studentCourseRepository.existsByIdStudentIdAndIdCourseId(studentId, courseId)) {
            throw new AlreadyEnrolledException("Student already enrolled in course: " + courseId);
        }
    }

    public void validateEnoughCoins(Student student, Course course) {
        BigDecimal balance = defaultZero(student.getCoins());
        BigDecimal price = defaultZero(course.getPrice());

        if (balance.compareTo(price) < 0) {
            throw new InsufficientCoinsException(balance, price);
        }
    }

    private static BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
