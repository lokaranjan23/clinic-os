package com.booking_service.controller;

import com.booking_service.requestDto.BookingConfirmationRequestDto;
import com.booking_service.requestDto.ReservationIdRequestDto;
import com.booking_service.response.ApiResponse;
import com.booking_service.responseDto.SlotConfirmOrReleaseResponseDto;
import com.booking_service.security.JwtService;
import com.booking_service.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/internal/booking")
@PreAuthorize("hasAuthority('ROLE_INTERNAL_SERVICE')")
public class BookingInternalController {

    private final BookingService bookingService;
    private final JwtService jwtService;

    public BookingInternalController(BookingService bookingService, JwtService jwtService) {
        this.bookingService = bookingService;
        this.jwtService = jwtService;
    }


    //http://localhost:8083/api/v1/internal/booking/confirm
    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<SlotConfirmOrReleaseResponseDto>> confirmBooking(
            @RequestBody BookingConfirmationRequestDto requestDto,
            HttpServletRequest request){
        SlotConfirmOrReleaseResponseDto responseDto = bookingService.confirmSlot(requestDto);
        ApiResponse<SlotConfirmOrReleaseResponseDto> response= new ApiResponse<>(
                "Booking Confirmed",
                responseDto
        );
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    //http://localhost:8083/api/v1/internal/booking/statusUpdate
    @PutMapping("/statusUpdate")
    public void statusUpdate(@RequestBody ReservationIdRequestDto requestDto){
        bookingService.statusUpdate(requestDto.getReservationId());
    }
}
