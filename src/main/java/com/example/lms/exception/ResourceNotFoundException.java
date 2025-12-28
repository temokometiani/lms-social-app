package com.example.lms.exception;

/**
 * Thrown when a requested resource (Student, Course, Lesson, etc.)
 * cannot be found in the system.
 *
 * Mapped to HTTP 404 NOT FOUND.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

