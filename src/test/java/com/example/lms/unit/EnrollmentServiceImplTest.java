package com.example.lms.unit;

import com.example.lms.course.model.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.course.service.CourseService;
import com.example.lms.exception.AlreadyEnrolledException;
import com.example.lms.student.dto.request.EnrollmentRequestDto;
import com.example.lms.student.dto.response.EnrollmentResponseDto;
import com.example.lms.student.model.Student;
import com.example.lms.student.model.StudentCourse;
import com.example.lms.student.repository.StudentCourseRepository;
import com.example.lms.student.repository.StudentRepository;
import com.example.lms.student.service.StudentService;
import com.example.lms.student.service.impl.EnrollmentServiceImpl;
import com.example.lms.student.validator.EnrollmentValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock
    StudentRepository studentRepository;

    @Mock
    CourseRepository courseRepository;

    @Mock
    StudentCourseRepository studentCourseRepository;

    @Mock
    EnrollmentValidator enrollmentValidator;

    @InjectMocks EnrollmentServiceImpl service;

    @Test
    void enrollAndPay_success_updatesCoins_savesEnrollment() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        var req = EnrollmentRequestDto.builder().studentId(studentId).courseId(courseId).build();

        Student student = Student.builder().id(studentId).coins(new BigDecimal("10")).firstName("A").lastName("B").build();
        Course course = Course.builder().id(courseId).price(new BigDecimal("3")).coinsPaid(new BigDecimal("0")).title("Java").build();

        when(studentRepository.findByIdForUpdate(studentId)).thenReturn(student);
        when(courseRepository.findByIdForUpdate(courseId)).thenReturn(course);

        EnrollmentResponseDto resp = service.enrollAndPay(req);

        // coins updated
        assertThat(student.getCoins()).isEqualByComparingTo("7");
        assertThat(course.getCoinsPaid()).isEqualByComparingTo("3");

        // saved join row
        verify(studentCourseRepository).save(any(StudentCourse.class));

        verify(enrollmentValidator, times(2)).validateNotAlreadyEnrolled(studentId, courseId);
        verify(enrollmentValidator).validateStudentExists(student, studentId);
        verify(enrollmentValidator).validateCourseExists(course, courseId);
        verify(enrollmentValidator).validateEnoughCoins(student, course);

        assertThat(resp.getStudentId()).isEqualTo(studentId);
        assertThat(resp.getCourseId()).isEqualTo(courseId);
    }

    @Test
    void enrollAndPay_studentMissing_throws() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        var req = EnrollmentRequestDto.builder().studentId(studentId).courseId(courseId).build();

        when(studentRepository.findByIdForUpdate(studentId)).thenReturn(null);

        doThrow(new IllegalArgumentException("no student"))
                .when(enrollmentValidator).validateStudentExists(null, studentId);

        assertThatThrownBy(() -> service.enrollAndPay(req))
                .isInstanceOf(IllegalArgumentException.class);

        verify(studentCourseRepository, never()).save(any());
    }
}
