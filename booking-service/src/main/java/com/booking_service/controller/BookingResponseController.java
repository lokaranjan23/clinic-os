package com.booking_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/booking-response")
public class BookingResponseController {
    //http://localhost:8083/api/v1/booking-response/payment-success/{bookingId}
    @GetMapping("/payment-success/{bookingId}")
    public ResponseEntity<Map<String, Object>> paymentSuccess(
            @PathVariable Long bookingId) {

        Map<String, Object> response = new HashMap<>();

        response.put("status", "SUCCESS");
        response.put("bookingId", bookingId);
        response.put("message", "Payment completed successfully. Appointment booking is confirmed.");

        return ResponseEntity.ok(response);
    }
    //http://localhost:8083/api/v1/booking-response/payment-failed/{bookingId}
    @GetMapping("/payment-failed/{bookingId}")
    public ResponseEntity<Map<String, Object>> paymentCancelOrFailed(
            @PathVariable Long bookingId) {

        Map<String, Object> response = new HashMap<>();

        response.put("status", "FAILED");
        response.put("bookingId", bookingId);
        response.put("message", "Payment Failed. Appointment not confirmed.");

        return ResponseEntity.ok(response);
    }
}
