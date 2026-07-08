package com.patient_service.exception;

public class InvalidPatientDataException extends RuntimeException{
    public InvalidPatientDataException(String message){
        super(message);
    }
}
