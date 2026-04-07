package com.example.lms.exception;

/**
 * Thrown when a business rule conflict occurs,
 * for example:
 *  - duplicate email
 *  - invalid state transition
 *
 * Mapped to HTTP 409 CONFLICT.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
