package com.example.lms.exception;
/**
 * Thrown when a student does not have enough coins
 * to purchase/enroll in a course.
 *
 * Mapped to HTTP 400 BAD REQUEST.
 */
public class InsufficientCoinsException extends RuntimeException {
    public InsufficientCoinsException(String message) {
        super(message);
    }
}
