package com.booking_service.requestDto;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentAndSlotStatusReserveDto {
    private Long doctorId;
    private LocalDate appointmentDate;
    private LocalTime slotTime;

    public AppointmentAndSlotStatusReserveDto(Long doctorId, LocalDate appointmentDate, LocalTime slotTime) {
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.slotTime = slotTime;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId =doctorId;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public LocalTime getSlotTime() {
        return slotTime;
    }

    public void setSlotTime(LocalTime slotTime) {
        this.slotTime = slotTime;
    }
}
