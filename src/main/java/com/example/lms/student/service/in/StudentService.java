package com.example.lms.student.service.in;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;

import java.util.List;
import java.util.UUID;

public interface StudentService {
    StudentResponseDto create(StudentRequestDto request);

    StudentResponseDto getById(UUID id);

    List<StudentResponseDto> getAll();

    StudentResponseDto update(UUID id, StudentRequestDto request);

    void delete(UUID id);
}
