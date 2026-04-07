package com.example.lms.exception;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
/**
 * Standard API error response returned to clients.
 * Used by GlobalExceptionHandler.
 */
@Data
@Builder
public class  ApiErrorResponse {
    // Time when the error occurred
    private OffsetDateTime timestamp;

    // HTTP status code (e.g. 400, 404, 409)
    private int status;

    // HTTP status reason phrase
    private String error;

    // Human-readable error message
    private String message;

    // Request path that caused the error
    private String path;

    // Field-level validation errors
    private List<FieldViolation> fieldViolations;

    @Data
    @Builder
    public static class FieldViolation {
        private String field;
        private String message;
    }
}
