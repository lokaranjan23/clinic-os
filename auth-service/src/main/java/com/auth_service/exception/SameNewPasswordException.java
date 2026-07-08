package com.auth_service.exception;

public class SameNewPasswordException extends RuntimeException{
    public SameNewPasswordException(String message){
        super(message);
    }
}
