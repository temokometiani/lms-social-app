package com.example.lms.student.service;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.model.Student;

import java.util.List;
import java.util.UUID;

public interface StudentService {
    StudentResponseDto create(StudentRequestDto request);

    StudentResponseDto getById(UUID id);

    List<StudentResponseDto> getAll();

    StudentResponseDto updateById(UUID id, StudentRequestDto request);

    void deleteById(UUID id);

    List<Student> getEnrolledStudents(UUID courseId);
}
