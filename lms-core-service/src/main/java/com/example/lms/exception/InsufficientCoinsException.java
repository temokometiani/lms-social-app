package com.example.lms.exception;

import java.math.BigDecimal;

/**
 * Thrown when a student does not have enough coins to enter course
 * Mapped to HTTP 400 BAD REQUEST.
 */
public class InsufficientCoinsException extends RuntimeException {

    public InsufficientCoinsException(BigDecimal balance, BigDecimal required) {
        super("Insufficient coins. Balance=" + balance + ", required=" + required);
    }
}