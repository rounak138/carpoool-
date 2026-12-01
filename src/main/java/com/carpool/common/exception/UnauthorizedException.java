package com.carpool.common.exception;

/**
 * Thrown when a user tries to access or modify a resource they do not own.
 */
public class UnauthorizedException extends AppException {

    public UnauthorizedException(String message) {
        super(message);
    }
}

