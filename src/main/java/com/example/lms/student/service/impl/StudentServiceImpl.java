package com.example.lms.student.service.impl;

import com.example.lms.student.dto.request.StudentRequestDto;
import com.example.lms.student.dto.response.StudentResponseDto;
import com.example.lms.student.mapper.StudentMapper;
import com.example.lms.student.model.Student;
import com.example.lms.student.repository.StudentRepository;
import com.example.lms.student.service.StudentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.UUID;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private static final String DEFAULT_LOCALE = "en";

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    private static final String STUDENT_WITH_EMAIL_ALREADY_EXISTS = "Student with email already exists :";
    private static final String STUDENT_NOT_FOUND = "Student not found :";


    @Override
    @Transactional
    public StudentResponseDto create(StudentRequestDto request) {
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(STUDENT_WITH_EMAIL_ALREADY_EXISTS + request.getEmail());
        }
        Student entity = studentMapper.toEntity(request);
        Student saved = studentRepository.save(entity);
        return studentMapper.toDto(saved);
    }

    @Override
    public StudentResponseDto getById(UUID id) {
        Student entity = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(STUDENT_NOT_FOUND + id));
        return studentMapper.toDto(entity);
    }

    @Override
    public Page<StudentResponseDto> getAll(Pageable pageable) {
        return studentRepository.findAll(pageable).map(studentMapper::toDto);
    }

    @Override
    @Transactional
    public StudentResponseDto updateById(UUID id, StudentRequestDto request) {
        Student entity = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(STUDENT_NOT_FOUND + id));

        // If email changes, enforce uniqueness
        if (!entity.getEmail().equals(request.getEmail()) && studentRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(STUDENT_WITH_EMAIL_ALREADY_EXISTS + request.getEmail());
        }

        entity.setFirstName(request.getFirstName());
        entity.setLastName(request.getLastName());
        entity.setEmail(request.getEmail());
        entity.setDateOfBirth(request.getDateOfBirth());
        entity.setCoins(request.getCoins());

        String locale = StringUtils.isBlank(request.getLocale())
                ? DEFAULT_LOCALE
                : request.getLocale().trim().toLowerCase();

        entity.setLocale(locale);

        Student saved = studentRepository.save(entity);
        return studentMapper.toDto(saved);
    }

    @Override
    public List<Student> getEnrolledStudents(UUID courseId) {
        return studentRepository.findStudentsByCourseId(courseId);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        if (!studentRepository.existsById(id)) {
            throw new EntityNotFoundException(STUDENT_NOT_FOUND + id);
        }
        studentRepository.deleteById(id);
    }
}

