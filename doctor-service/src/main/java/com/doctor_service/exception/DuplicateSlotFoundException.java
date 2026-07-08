package com.doctor_service.exception;

public class DuplicateSlotFoundException extends RuntimeException {
    public DuplicateSlotFoundException(String message) {
        super(message);
    }
}
