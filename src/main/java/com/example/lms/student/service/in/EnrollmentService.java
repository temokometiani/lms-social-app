package com.example.lms.student.service.in;

import com.example.lms.student.dto.request.EnrollmentRequestDto;
import com.example.lms.student.dto.response.EnrollmentResponseDto;

public interface EnrollmentService {
    EnrollmentResponseDto enrollAndPay(EnrollmentRequestDto request);
}
