package com.patient_service.exception;

public class PatientAlreadyExistsException extends RuntimeException{
    public PatientAlreadyExistsException(String message){
        super(message);
    }
}
