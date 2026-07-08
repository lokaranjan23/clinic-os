package com.booking_service.responseDto;

import java.time.LocalDateTime;

public class SlotReservationResponseDto {
    private Long bookingId;
    private String reservationId;
    private PaymentResponseDto paymentResponseDto;
    private LocalDateTime expiresAt;

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public PaymentResponseDto getPaymentResponseDto() {
        return paymentResponseDto;
    }

    public void setPaymentResponseDto(PaymentResponseDto paymentResponseDto) {
        this.paymentResponseDto = paymentResponseDto;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
