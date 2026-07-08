package com.booking_service.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.booking_service.response.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.security.access.AccessDeniedException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log= LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(InvalidBookingDataException.class)
    public ResponseEntity<ErrorResponse> invalidBookingDataException(InvalidBookingDataException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "INVALID_BOOKING_DATA",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ReservationIdMismatchException.class)
    public ResponseEntity<ErrorResponse> reservationIdMismatchException(ReservationIdMismatchException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "INVALID_RESERVATION_DATA",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(PaymentNotCompletedException.class)
    public ResponseEntity<ErrorResponse> paymentNotCompletedException(PaymentNotCompletedException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "PAYMENT_NOT_COMPLETED",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> accessDeniedException(AccessDeniedException ex,HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "ACCESS_DENIED",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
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

    @ExceptionHandler(SlotReservationFailedException.class)
    public ResponseEntity<ErrorResponse> slotReservationFailedException(SlotReservationFailedException ex,HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "SLOT_RESERVATION_UNSUCCESSFUL",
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


    @ExceptionHandler(SlotConfirmationFailedException.class)
    public ResponseEntity<ErrorResponse> slotConfirmationFailedException(SlotConfirmationFailedException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "SLOT_CONFIRMATION_FAILED",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(BookingNotFoundException.class)
    public ResponseEntity<ErrorResponse> bookingNotFoundException(BookingNotFoundException ex,
                                                                  HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "BOOKING_NOT_FOUND",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }



}
