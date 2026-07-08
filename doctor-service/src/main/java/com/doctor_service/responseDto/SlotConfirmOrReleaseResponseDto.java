package com.doctor_service.responseDto;

import com.doctor_service.enums.SlotStatus;
import com.doctor_service.enums.StatusResponse;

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
