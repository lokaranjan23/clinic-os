package com.booking_service.exception;

public class ReservationIdMismatchException extends RuntimeException {
    public ReservationIdMismatchException(String message) {
    super(message);
    }
}
