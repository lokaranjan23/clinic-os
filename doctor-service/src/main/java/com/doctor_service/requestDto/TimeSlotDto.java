package com.doctor_service.requestDto;

import java.time.LocalTime;

public class TimeSlotDto {

    private Long id;
    private LocalTime time;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }
}