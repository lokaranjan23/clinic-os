package com.doctor_service.requestDto;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentAndSlotStatusReserveDto {
    private Long doctorId;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setId(Long doctorId) {
        this.doctorId =doctorId;
    }

    private LocalDate appointmentDate;
    private LocalTime slotTime;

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
