package com.doctor_service.exception;

public class CustomAccessDeniedException extends RuntimeException{
    public CustomAccessDeniedException(String message){
        super(message);
    }
}
