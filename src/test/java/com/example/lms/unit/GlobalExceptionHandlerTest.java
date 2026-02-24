package com.example.lms.unit;

import com.example.lms.exception.*;
import com.example.lms.exception.handler.GlobalExceptionHandler;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/v1/test");
    }

    @Test
    void handleNotFound_returns404() {
        EntityNotFoundException ex = new EntityNotFoundException("Student not found: 1");

        ResponseEntity<ApiErrorResponse> resp = handler.handleNotFound(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(404);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().getMessage()).contains("Student not found");
        assertThat(resp.getBody().getPath()).isEqualTo("/api/v1/test");
        assertThat(resp.getBody().getFieldViolations()).isEmpty();
    }

    @Test
    void handleConflict_forAlreadyEnrolled_returns409() {
        AlreadyEnrolledException ex = new AlreadyEnrolledException("Student already enrolled in course: X");

        ResponseEntity<ApiErrorResponse> resp = handler.handleConflict(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(409);
        assertThat(resp.getBody().getMessage()).contains("already enrolled");
        assertThat(resp.getBody().getPath()).isEqualTo("/api/v1/test");
    }

    @Test
    void handleConflict_forConflictException_returns409() {
        ConflictException ex = new ConflictException("duplicate email");

        ResponseEntity<ApiErrorResponse> resp = handler.handleConflict(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(409);
        assertThat(resp.getBody().getMessage()).isEqualTo("duplicate email");
    }

    @Test
    void handleInsufficientCoins_returns400() {
        InsufficientCoinsException ex = new InsufficientCoinsException(new BigDecimal("1.00"), new BigDecimal("3.00"));

        ResponseEntity<ApiErrorResponse> resp = handler.handleInsufficientCoins(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(400);
        assertThat(resp.getBody().getMessage()).contains("Insufficient coins");
    }

    @Test
    void handleIllegalArgument_returns400() {
        IllegalArgumentException ex = new IllegalArgumentException("bad request");

        ResponseEntity<ApiErrorResponse> resp = handler.handleIllegalArgument(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(400);
        assertThat(resp.getBody().getMessage()).isEqualTo("bad request");
    }

    @Test
    void handleNotReadable_returns400() {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("bad json");

        ResponseEntity<ApiErrorResponse> resp = handler.handleNotReadable(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(400);
        assertThat(resp.getBody().getMessage()).isEqualTo("Malformed JSON request");
    }

    @Test
    void handleTypeMismatch_returns400_withParamName() {
        MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);
        when(ex.getName()).thenReturn("id");

        ResponseEntity<ApiErrorResponse> resp = handler.handleTypeMismatch(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(400);
        assertThat(resp.getBody().getMessage()).isEqualTo("Invalid parameter: id");
    }

    @Test
    void handleAccessDenied_returns403() {
        AccessDeniedException ex = new AccessDeniedException("forbidden");

        ResponseEntity<ApiErrorResponse> resp = handler.handleAccessDenied(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(403);
        assertThat(resp.getBody().getMessage()).isEqualTo("Access denied");
    }

    @Test
    void handleAuthentication_returns401() {
        AuthenticationException ex = new AuthenticationException("no auth") {};

        ResponseEntity<ApiErrorResponse> resp = handler.handleAuthentication(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(401);
        assertThat(resp.getBody().getMessage()).isEqualTo("Authentication required");
    }

    @Test
    void handleUnexpected_returns500_andHidesDetails() {
        Exception ex = new RuntimeException("db password leaked");

        ResponseEntity<ApiErrorResponse> resp = handler.handleUnexpected(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(500);
        assertThat(resp.getBody().getMessage()).isEqualTo("Unexpected error");
    }

    @Test
    void handleValidation_returns400_withFieldViolations() {

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        var bindingResult = new org.springframework.validation.BeanPropertyBindingResult(new Object(), "obj");
        bindingResult.addError(new org.springframework.validation.FieldError("obj", "email", "must not be blank"));
        bindingResult.addError(new org.springframework.validation.FieldError("obj", "coins", "must be positive"));

        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ApiErrorResponse> resp = handler.handleValidation(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(400);
        assertThat(resp.getBody().getMessage()).isEqualTo("Validation failed");
        assertThat(resp.getBody().getFieldViolations()).hasSize(2);
        assertThat(resp.getBody().getFieldViolations())
                .extracting(ApiErrorResponse.FieldViolation::getField)
                .containsExactlyInAnyOrder("email", "coins");
    }
}