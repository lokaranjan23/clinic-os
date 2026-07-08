package com.doctor_service.exception;

public class InvalidDoctorDataException extends RuntimeException{
    public InvalidDoctorDataException(String message){
        super(message);
    }
}
