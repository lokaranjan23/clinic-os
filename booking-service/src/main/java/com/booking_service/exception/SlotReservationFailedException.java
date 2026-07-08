package com.booking_service.exception;

public class SlotReservationFailedException extends RuntimeException{
    public SlotReservationFailedException(String message){
        super(message);
    }
}
