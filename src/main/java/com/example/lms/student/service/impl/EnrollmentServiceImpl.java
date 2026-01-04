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
import com.example.lms.student.service.in.EnrollmentService;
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

    @Override
    @Transactional
    public EnrollmentResponseDto enrollAndPay(EnrollmentRequestDto request) {
        UUID studentId = request.getStudentId();
        UUID courseId = request.getCourseId();

        // 0) Fast duplicate check (no lock yet)
        if (studentCourseRepository.existsByIdStudentIdAndIdCourseId(studentId, courseId)) {
            throw new AlreadyEnrolledException("Student already enrolled in course: " + courseId);
        }

        // 1) Lock student row (prevents double spend)
        Student student = studentRepository.findByIdForUpdate(studentId);
        if (student == null) {
            throw new EntityNotFoundException("Student not found: " + studentId);
        }

        // 2) Lock course row (prevents lost-update on coinsPaid)
        Course course = courseRepository.findByIdForUpdate(courseId);
        if (course == null) {
            throw new EntityNotFoundException("Course not found: " + courseId);
        }

        // 3) Re-check duplicate enrollment AFTER locks (handles race better)
        if (studentCourseRepository.existsByIdStudentIdAndIdCourseId(studentId, courseId)) {
            throw new AlreadyEnrolledException("Student already enrolled in course: " + courseId);
        }

        // 4) Validate funds
        BigDecimal balance = defaultZero(student.getCoins());
        BigDecimal price = defaultZero(course.getPrice());

        if (balance.compareTo(price) < 0) {
            throw new InsufficientCoinsException(balance, price);
        }

        // 5) Update balances
        student.setCoins(balance.subtract(price));
        course.setCoinsPaid(defaultZero(course.getCoinsPaid()).add(price));

        // 6) Persist join row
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


