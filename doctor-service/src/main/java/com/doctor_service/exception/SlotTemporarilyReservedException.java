package com.doctor_service.exception;

public class SlotTemporarilyReservedException extends RuntimeException{
    public SlotTemporarilyReservedException(String message){
        super(message);
    }
}
