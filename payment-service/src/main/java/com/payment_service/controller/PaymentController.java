package com.payment_service.controller;

import com.payment_service.responseDto.PaymentStatusResponseDto;
import com.payment_service.service.PaymentService;
import com.payment_service.requestDto.CreatePaymentRequestDto;
import com.payment_service.responseDto.PaymentResponseDto;
import com.stripe.exception.StripeException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    //http://localhost:8085/api/v1/payment/create
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('ROLE_INTERNAL_SERVICE')")
    public PaymentResponseDto createPayment(
            @RequestBody CreatePaymentRequestDto requestDto) throws StripeException {

        PaymentResponseDto paymentResponse = paymentService.createPayment(requestDto);
        return paymentResponse;
    }
    //http://localhost:8085/api/v1/payment/webhook
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signature) throws Exception {


        paymentService.handleWebhook(payload, signature);
        return ResponseEntity.ok("Booking Confirmed");

    }
    //http://localhost:8085/api/v1/payment/status
    @GetMapping("/status")
    @PreAuthorize("hasAuthority('ROLE_INTERNAL_SERVICE')")
    public PaymentStatusResponseDto getStatus(Long bookingId){
        PaymentStatusResponseDto paymentStatus = paymentService.getPaymentStatus(bookingId);
        return paymentStatus;
    }
}

