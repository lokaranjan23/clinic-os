package com.payment_service.exception;

public class SessionCreationException extends RuntimeException{
    public SessionCreationException(String message){
        super(message);
    }
}
