package com.doctor_service.exception;

public class EmptyTimeSlotException extends RuntimeException {
    public EmptyTimeSlotException(String message) {
        super (message);
    }
}
