package com.payment_service.exception;

import com.payment_service.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private final static Logger log= LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(SessionCreationException.class)
    public ResponseEntity<ErrorResponse> sessionCreationResponse(SessionCreationException ex,
                                                                 HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);

        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "UNABLE_TO_CREATE_SESSION",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }

    @ExceptionHandler(PaymentAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> paymentAlreadyExistsException(PaymentAlreadyExistsException ex,
                                                                       HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);

        ErrorResponse error= new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "PAYMENT_ALREADY_EXISTS_FOR_BOOKING",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }
    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ErrorResponse> paymentNotFoundException(PaymentNotFoundException ex,
                                                                       HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);

        ErrorResponse error= new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "PAYMENT_NOT_FOUND",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }

    @ExceptionHandler(UnauthorizedAccessException.class)
    public ResponseEntity<ErrorResponse> unauthorizedAccessException(UnauthorizedAccessException ex,HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "UNAUTHORIZED_ACCESS_LOGIN_AGAIN",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_SERVER_ERROR",
                "Something went wrong",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }
}
