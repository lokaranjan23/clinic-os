package com.booking_service.controller;


import com.booking_service.requestDto.BookingRequestDto;
import com.booking_service.response.ApiResponse;
import com.booking_service.responseDto.BookingResponseDto;
import com.booking_service.responseDto.FetchBookingDetailsDto;
import com.booking_service.responseDto.SlotReservationResponseDto;
import com.booking_service.security.JwtService;
import com.booking_service.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@PreAuthorize("hasAuthority('ROLE_PATIENT')")
@RequestMapping("/api/v1/booking")
public class PatientBookingController {

    private BookingService bookingService;
    private JwtService jwtService;

    public PatientBookingController(BookingService bookingService, JwtService jwtService)
    {
        this.bookingService = bookingService;
        this.jwtService = jwtService;
    }
    //http://localhost:8083/api/v1/booking
    @PostMapping
    public ResponseEntity<ApiResponse<SlotReservationResponseDto>> reserveBooking(
            @RequestBody BookingRequestDto requestDto,
            HttpServletRequest request){
        String authHeader= request.getHeader("Authorization");
        String token= authHeader.substring(7);
        Long userId = jwtService.extractUserId(token);
        SlotReservationResponseDto responseDto = bookingService.reserveSlot(requestDto, userId);
        ApiResponse<SlotReservationResponseDto> response = new ApiResponse<>(
                "Slot reserved. Proceed to payment.",
                responseDto
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    //http://localhost:8083/api/v1/booking/myBookings
    @GetMapping("/myBookings")
    public ResponseEntity<ApiResponse<List<FetchBookingDetailsDto>>> getMyBookings(
            HttpServletRequest request
            ){
        String authHeader= request.getHeader("Authorization");
        String token= authHeader.substring(7);
        Long userId = jwtService.extractUserId(token);
        List<FetchBookingDetailsDto> allBookings = bookingService.getPatientBookingDetails(userId);
        String message= !allBookings.isEmpty() ? "Patient Bookings found" : "No bookings found";
        ApiResponse<List<FetchBookingDetailsDto>> response = new ApiResponse<>(
                message,
                allBookings
        );
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    //http://localhost:8083/api/v1/booking/{bookingId}
    @GetMapping("/{bookingId}")
    public ResponseEntity<ApiResponse<BookingResponseDto>> getBookingDetails(
            @PathVariable Long bookingId,
            HttpServletRequest request){
        String authHeader= request.getHeader("Authorization");
        String token= authHeader.substring(7);
        Long userId = jwtService.extractUserId(token);
        BookingResponseDto responseDto = bookingService.getBookingDetails(bookingId, userId);
        ApiResponse<BookingResponseDto> response= new ApiResponse<>(
                "Booking Details fetched successfully",
                responseDto
        );
        return ResponseEntity.ok(response);
    }

}
