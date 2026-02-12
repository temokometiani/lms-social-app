package com.example.lms.exception.handler;

import com.example.lms.exception.AlreadyEnrolledException;
import com.example.lms.exception.ApiErrorResponse;
import com.example.lms.exception.ConflictException;
import com.example.lms.exception.InsufficientCoinsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Global exception handler for the LMS REST API.
 *
 * Responsibilities:
 *  - Convert exceptions thrown by controllers/services into a consistent JSON error response.
 *  - Keep controllers clean (no try/catch in controllers).
 *  - Provide meaningful HTTP status codes:
 *      400 - validation errors, malformed JSON, bad arguments, insufficient coins
 *      404 - resource not found
 *      409 - business conflicts (duplicate resources, already enrolled)
 *      500 - unexpected internal errors
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String VALIDATION_FAILED = "Validation failed";
    private static final String MALFORMED_JSON = "Malformed JSON request";
    private static final String INVALID_PARAMETER = "Invalid parameter: ";
    private static final String UNEXPECTED_ERROR_MESSAGE = "Unexpected error";
    private static final String AUTHENTICATION_REQUIRED = "Authentication required";
    private static final String ACCESS_DENIED = "Access denied";

    /**
     * Handles DTO validation errors triggered by @Valid.
     * Example: missing required field, invalid email format, negative values, etc.
     *
     * Returns HTTP 400 and includes field-level error details.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                             HttpServletRequest request) {

        List<ApiErrorResponse.FieldViolation> violations = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> ApiErrorResponse.FieldViolation.builder()
                        .field(fe.getField())
                        .message(fe.getDefaultMessage())
                        .build())
                .toList();

        return build(HttpStatus.BAD_REQUEST, VALIDATION_FAILED, request.getRequestURI(), violations);
    }

    /**
     * Handles malformed JSON requests (invalid JSON format) or wrong JSON field types.
     * Example: "coins": "abc" instead of a number.
     *
     * Returns HTTP 400.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleNotReadable(HttpMessageNotReadableException ex,
                                                              HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, MALFORMED_JSON, request.getRequestURI());
    }

    /**
     * Handles invalid path/query parameter types.
     * Example: /api/v1/students/not-a-uuid where UUID is expected.
     *
     * Returns HTTP 400.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                               HttpServletRequest request) {
        return build(
                HttpStatus.BAD_REQUEST,
                INVALID_PARAMETER + ex.getName(),
                request.getRequestURI()
        );
    }

    /**
     * Handles "resource not found" cases. In your current code you throw EntityNotFoundException
     * in services (e.g. Student not found, Course not found).
     *
     * Returns HTTP 404.
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(EntityNotFoundException ex,
                                                           HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    /**
     * Handles business conflict errors such as:
     *  - student is already enrolled in the course
     *  - duplicate student email (recommended: throw ConflictException)
     *
     * Returns HTTP 409.
     */
    @ExceptionHandler({AlreadyEnrolledException.class, ConflictException.class})
    public ResponseEntity<ApiErrorResponse> handleConflict(RuntimeException ex,
                                                           HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI());
    }

    /**
     * Handles cases when student has insufficient coins to purchase/enroll in a course.
     *
     * Returns HTTP 400.
     */
    @ExceptionHandler(InsufficientCoinsException.class)
    public ResponseEntity<ApiErrorResponse> handleInsufficientCoins(InsufficientCoinsException ex,
                                                                    HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
    }

    /**
     * Handles generic bad request errors thrown manually in code.
     * NOTE: For business conflicts (duplicates), prefer ConflictException (409) instead.
     *
     * Returns HTTP 400.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException ex,
                                                                  HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
    }

    /**
     * Handles unauthenticated access (401).
     * Example: no Basic Auth / no Bearer token / invalid token
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthentication(AuthenticationException ex,
                                                                 HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, AUTHENTICATION_REQUIRED, request.getRequestURI());
    }

    /**
     * Handles forbidden access (403).
     * Example: authenticated user without MANAGER role
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException ex,
                                                               HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, ACCESS_DENIED, request.getRequestURI());
    }

    /**
     * Fallback handler for any unhandled exception.
     * Keeps internal exception details hidden from API clients.
     *
     * Returns HTTP 500.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception ex,
                                                             HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR_MESSAGE, request.getRequestURI());
    }

    /**
     * Helper method to create the standardized API error response (no field violations).
     */
    private ResponseEntity<ApiErrorResponse> build(HttpStatus status,
                                                   String message,
                                                   String path) {
        return build(status, message, path, List.of());
    }

    /**
     * Helper method to create the standardized API error response.
     */
    private ResponseEntity<ApiErrorResponse> build(HttpStatus status,
                                                   String message,
                                                   String path,
                                                   List<ApiErrorResponse.FieldViolation> violations) {

        ApiErrorResponse body = ApiErrorResponse.builder()
                .timestamp(OffsetDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .fieldViolations(Objects.requireNonNullElse(violations, List.of()))
                .build();

        return ResponseEntity.status(status).body(body);
    }
}
