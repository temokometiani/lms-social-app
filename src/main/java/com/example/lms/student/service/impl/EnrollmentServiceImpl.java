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

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentCourseRepository studentCourseRepository;

    @Override
    @Transactional
    public EnrollmentResponseDto enrollAndPay(EnrollmentRequestDto request) {
        // 1) Lock student row to avoid double-spend
        Student student = studentRepository.findByIdForUpdate(request.getStudentId());
        if (student == null) {
            throw new EntityNotFoundException("Student not found: " + request.getStudentId());
        }

        // 2) Load course
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new EntityNotFoundException("Course not found: " + request.getCourseId()));

        // 3) Prevent duplicate enrollment
        if (studentCourseRepository.existsByIdStudentIdAndIdCourseId(student.getId(), course.getId())) {
            throw new AlreadyEnrolledException("Student already enrolled in course: " + course.getId());
        }

        // 4) Validate funds
        BigDecimal studentCoins = defaultZero(student.getCoins());
        BigDecimal price = defaultZero(course.getPrice());
        if (studentCoins.compareTo(price) < 0) {
            throw new InsufficientCoinsException(
                    "Insufficient coins. Balance=" + studentCoins + ", required=" + price
            );
        }

        // 5) Update balances (REQUIRED by your logic)
        student.setCoins(studentCoins.subtract(price));

        BigDecimal coinsPaid = defaultZero(course.getCoinsPaid());
        course.setCoinsPaid(coinsPaid.add(price));

        // 6) Persist enrollment row
        StudentCourseId id = new StudentCourseId(student.getId(), course.getId());
        StudentCourse enrollment = StudentCourse.builder()
                .id(id)
                .student(student)
                .course(course)
                .build();
        studentCourseRepository.save(enrollment);

        // No need to call save(student/course) explicitly; JPA dirty-checking will flush on commit.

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

