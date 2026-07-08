package com.payment_service.responseDto;

import com.payment_service.enums.BookingStatusResponse;

public class SlotConfirmOrReleaseResponseDto {

    private BookingStatusResponse status; // CONFIRMED
    private String message;

    public BookingStatusResponse getStatus() {
        return status;
    }

    public void setStatus(BookingStatusResponse status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
