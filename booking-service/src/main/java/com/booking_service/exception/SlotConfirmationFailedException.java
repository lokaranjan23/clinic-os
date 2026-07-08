package com.booking_service.exception;

public class SlotConfirmationFailedException extends RuntimeException {
    public SlotConfirmationFailedException(String message) {
        super(message);
    }
}
