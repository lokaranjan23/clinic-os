package com.doctor_service.exception;

public class NoDoctorsFoundException extends RuntimeException{

    public NoDoctorsFoundException(String message){
        super(message);
    }
}
