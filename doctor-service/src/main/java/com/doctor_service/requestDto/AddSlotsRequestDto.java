package com.doctor_service.requestDto;

import java.util.List;

public class AddSlotsRequestDto {
    private List<DoctorAppointmentScheduleDto> schedulesDto;

    public List<DoctorAppointmentScheduleDto> getSchedulesDto() {
        return schedulesDto;
    }

    public void setSchedulesDto(List<DoctorAppointmentScheduleDto> schedulesDto) {
        this.schedulesDto = schedulesDto;
    }
}
