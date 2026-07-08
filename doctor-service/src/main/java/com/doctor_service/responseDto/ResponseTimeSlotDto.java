package com.doctor_service.responseDto;

import com.doctor_service.entity.DoctorAppointmentSchedule;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalTime;

public class ResponseTimeSlotDto {


    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }




        private LocalTime time;



}
