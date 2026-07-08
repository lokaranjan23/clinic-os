package com.doctor_service.exception;

import com.doctor_service.response.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log= LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(DoctorNotFoundException.class)
    public ResponseEntity<ErrorResponse> doctorNotFoundException(DoctorNotFoundException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "DOCTOR_NOT_FOUND",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(DoctorAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> doctorAlreadyExistsException(DoctorAlreadyExistsException ex,HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "DOCTOR_ALREADY_EXISTS",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }

    @ExceptionHandler(NoDoctorsFoundException.class)
    public ResponseEntity<ErrorResponse> noDoctorsFoundException(NoDoctorsFoundException ex,HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "NO_DOCTORS_FOUND",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(InvalidDoctorDataException.class)
    public ResponseEntity<ErrorResponse> invalidDoctorDataException(InvalidDoctorDataException ex,HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_DOCTOR_DATA",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    @ExceptionHandler(CustomAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> customAccessDeniedException(CustomAccessDeniedException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);

        ErrorResponse error=new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "ACCESS_NOT_ALLOWED",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> accessDeniedException(CustomAccessDeniedException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        System.out.println("GLOBAL ACCESS DENIED HANDLER");
        ErrorResponse error=new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "ACCESS_DENIED",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(error);
    }


    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> resourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "RESOURCE_NOT_FOUND",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(SlotNotFoundException.class)
    public ResponseEntity<ErrorResponse> slotNotFoundException(SlotNotFoundException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "SLOT_NOT_FOUND",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(SlotAlreadyBookedException.class)
    public ResponseEntity<ErrorResponse> slotAlreadyBookedException(SlotAlreadyBookedException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "SLOT_ALREADY_BOOKED",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }

    @ExceptionHandler(SlotNotReservedException.class)
    public ResponseEntity<ErrorResponse> slotNotReservedException(SlotNotReservedException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "SLOT_NOT_RESERVED",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }

    @ExceptionHandler(SlotTemporarilyReservedException.class)
    public ResponseEntity<ErrorResponse> slotTemporarilyReservedException(SlotTemporarilyReservedException ex, HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "SLOT_TEMPORARILY_RESERVED",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }

    @ExceptionHandler(InvalidReservationIdException.class)
    public ResponseEntity<ErrorResponse> invalidReservationIdException(InvalidReservationIdException ex,HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_RESERVATION_ID",
                ex.getMessage(),
                request.getRequestURI()
        );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(error);
    }

    @ExceptionHandler(DuplicateSlotFoundException.class)
    public ResponseEntity<ErrorResponse> duplicateSlotFoundException(DuplicateSlotFoundException ex,HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "DUPLICATE_SLOT_FOUND",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }

    @ExceptionHandler(EmptyTimeSlotException.class)
    public ResponseEntity<ErrorResponse> emptyTimeSlotException(EmptyTimeSlotException ex,HttpServletRequest request){
        log.error("Error occurred: {}", ex.getMessage(), ex);
        ErrorResponse error=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "EMPTY_TIMESLOTS",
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
        System.out.println(ex.getClass().getName());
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
