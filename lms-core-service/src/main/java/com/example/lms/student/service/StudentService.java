package com.example.lms.student.service;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface StudentService {
    StudentResponseDto create(StudentRequestDto request);

    StudentResponseDto getById(UUID id);

    Page<StudentResponseDto> getAll(Pageable pageable);

    StudentResponseDto updateById(UUID id, StudentRequestDto request);

    void deleteById(UUID id);

    List<Student> getEnrolledStudents(UUID courseId);
}
