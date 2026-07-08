package com.doctor_service.entity;

import com.doctor_service.enums.SlotStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "time_slots")
public class TimeSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalTime time;

    @Column(nullable=false)
    @Enumerated(EnumType.STRING)
    private SlotStatus status=SlotStatus.AVAILABLE;


    @ManyToOne(fetch =  FetchType.LAZY)
    @JoinColumn(name = "doctor_appointment_schedule_id", nullable = false)
    @JsonIgnore
    private DoctorAppointmentSchedule appointmentSchedule;

    private String reservationId;

    private LocalDateTime blockedUntil;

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


    public DoctorAppointmentSchedule getAppointmentSchedule() {
        return appointmentSchedule;
    }

    public void setAppointmentSchedule(DoctorAppointmentSchedule appointmentSchedule) {
        this.appointmentSchedule = appointmentSchedule;
    }
    public SlotStatus getStatus() {
        return status;
    }

    public void setStatus(SlotStatus status) {
        this.status = status;
    }


    public LocalDateTime getBlockedUntil() {
        return blockedUntil;
    }

    public void setBlockedUntil(LocalDateTime blockedUntil) {
        this.blockedUntil = blockedUntil;
    }
    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }
}

