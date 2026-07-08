package com.doctor_service.responseDto;

import com.doctor_service.entity.Doctor;
import com.doctor_service.entity.TimeSlot;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

public class ResponseAppointmentScheduleDto {


    private LocalDate date;


    private List<ResponseTimeSlotDto> timeSlots;


    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }



    public List<ResponseTimeSlotDto> getTimeSlots() {
        return timeSlots;
    }

    public void setTimeSlots(List<ResponseTimeSlotDto> timeSlots) {
        this.timeSlots = timeSlots;
    }






}
