package com.booking_service.responseDto;

import com.booking_service.enums.StatusResponse;

public class SlotConfirmOrReleaseResponseDto {

    private StatusResponse status; // CONFIRMED
    private String message;

    public StatusResponse getStatus() {
        return status;
    }

    public void setStatus(StatusResponse status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
