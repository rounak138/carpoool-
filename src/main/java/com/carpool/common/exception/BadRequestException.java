package com.carpool.common.exception;

/**
 * Thrown when incoming request parameters or business constraints are invalid.
 */
public class BadRequestException extends AppException {

    public BadRequestException(String message) {
        super(message);
    }
}

