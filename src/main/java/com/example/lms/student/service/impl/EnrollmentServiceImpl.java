package com.example.lms.student.service.impl;

import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.exception.AlreadyEnrolledException;
import com.example.lms.exception.InsufficientCoinsException;
import com.example.lms.student.dto.request.EnrollmentRequestDto;
import com.example.lms.student.dto.response.EnrollmentResponseDto;
import com.example.lms.student.helper.StudentCourseId;
import com.example.lms.student.model.Student;
import com.example.lms.student.model.StudentCourse;
import com.example.lms.student.repository.StudentCourseRepository;
import com.example.lms.student.repository.StudentRepository;
import com.example.lms.student.service.EnrollmentService;
import com.example.lms.student.validator.EnrollmentValidator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final EnrollmentValidator enrollmentValidator;

    @Override
    @Transactional
    public EnrollmentResponseDto enrollAndPay(EnrollmentRequestDto request) {
        UUID studentId = request.getStudentId();
        UUID courseId = request.getCourseId();

        //  Fast duplicate check (no lock yet)
        enrollmentValidator.validateNotAlreadyEnrolled(studentId, courseId);


        //  Lock  rows
        Student student = studentRepository.findByIdForUpdate(studentId);
        enrollmentValidator.validateStudentExists(student, studentId);

        Course course = courseRepository.findByIdForUpdate(courseId);
        enrollmentValidator.validateCourseExists(course, courseId);

        // re-check after locks (race-condition safe)
        enrollmentValidator.validateNotAlreadyEnrolled(studentId, courseId);


        // validate business rule
        enrollmentValidator.validateEnoughCoins(student, course);


        // update balances
        BigDecimal price = defaultZero(course.getPrice());
        student.setCoins(defaultZero(student.getCoins()).subtract(price));
        course.setCoinsPaid(defaultZero(course.getCoinsPaid()).add(price));

        // persist join row
        StudentCourse enrollment = StudentCourse.builder()
                .id(new StudentCourseId(studentId, courseId))
                .student(student)
                .course(course)
                .build();

        studentCourseRepository.save(enrollment);

        return EnrollmentResponseDto.builder()
                .studentId(student.getId())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .courseId(course.getId())
                .courseTitle(course.getTitle())
                .enrolledAt(LocalDateTime.now())
                .build();
    }

    private static BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}


