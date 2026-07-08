package com.auth_service.exception;

public class AlreadyLoggedOutException extends RuntimeException {
    public AlreadyLoggedOutException(String message) {
        super(message);
    }
}
