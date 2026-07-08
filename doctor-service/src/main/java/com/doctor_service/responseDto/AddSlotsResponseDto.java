package com.doctor_service.responseDto;

public class AddSlotsResponseDto {
    private int schedulesAdded;
    private int slotsAdded;

    public AddSlotsResponseDto(int schedulesAdded, int slotsAdded) {
        this.schedulesAdded = schedulesAdded;
        this.slotsAdded = slotsAdded;
    }

    public int getSlotsAdded() {
        return slotsAdded;
    }

    public int getSchedulesAdded() {
        return schedulesAdded;
    }
}
