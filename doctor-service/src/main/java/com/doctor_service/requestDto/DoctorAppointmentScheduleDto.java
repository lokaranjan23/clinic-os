package com.doctor_service.requestDto;

import java.time.LocalDate;
import java.util.List;

public class DoctorAppointmentScheduleDto {

    private Long id;
    private LocalDate date;

    private List<TimeSlotDto> timeSlots;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<TimeSlotDto> getTimeSlots() {
        return timeSlots;
    }

    public void setTimeSlots(List<TimeSlotDto> timeSlots) {
        this.timeSlots = timeSlots;
    }
}