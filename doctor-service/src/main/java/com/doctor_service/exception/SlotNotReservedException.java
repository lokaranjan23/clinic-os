package com.doctor_service.exception;

public class SlotNotReservedException extends RuntimeException {
    public SlotNotReservedException(String message) {
    super(message);
    }
}
