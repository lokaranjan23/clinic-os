package com.booking_service.controller;

import com.booking_service.enums.BookingStatus;
import com.booking_service.response.ApiResponse;
import com.booking_service.responseDto.FetchBookingDetailsDto;
import com.booking_service.security.JwtService;
import com.booking_service.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ROLE_DOCTOR')")
@RequestMapping("/api/v1/booking/doctor")
public class DoctorBookingController {
    private final BookingService bookingService;
    public final JwtService jwtService;

    public DoctorBookingController(BookingService bookingService, JwtService jwtService) {
        this.bookingService = bookingService;
        this.jwtService = jwtService;
    }
    //http://localhost:8083/api/v1/booking/doctor/mySchedules
    @GetMapping("/mySchedules")
    public ResponseEntity<ApiResponse<List<FetchBookingDetailsDto>>>
    getAllBookingsDoctor(HttpServletRequest request){
        String authHeader= request.getHeader("Authorization");
        String token=authHeader.substring(7);
        Long userId= jwtService.extractUserId(token);

        List<FetchBookingDetailsDto> responseDto = bookingService.getAllBookingsDoctor(userId);
        ApiResponse<List<FetchBookingDetailsDto>> response=new ApiResponse<>(
                "Schedules fetched",
                responseDto
        );
        return ResponseEntity.ok(response);
    }
}
