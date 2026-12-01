package com.carpool.common.exception;

/**
 * Thrown when an operation conflicts with existing state (e.g. duplicate email, plate number, or double booking).
 */
public class ConflictException extends AppException {

    public ConflictException(String message) {
        super(message);
    }
}

