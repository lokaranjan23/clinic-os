package com.doctor_service.exception;

public class InvalidReservationIdException extends RuntimeException{
    public InvalidReservationIdException(String message){
        super(message);
    }
}
