package com.example.lms.exception;
/**
 * Thrown when a student attempts to enroll in a course
 * that they are already enrolled in.
 *
 * Mapped to HTTP 409 CONFLICT.
 */
public class AlreadyEnrolledException extends RuntimeException {
    public AlreadyEnrolledException(String message) {
        super(message);
    }
}

