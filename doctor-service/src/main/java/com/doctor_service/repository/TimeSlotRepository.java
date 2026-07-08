package com.doctor_service.repository;

import com.doctor_service.entity.Doctor;
import com.doctor_service.entity.TimeSlot;
import com.doctor_service.enums.SlotStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public interface TimeSlotRepository extends JpaRepository<TimeSlot,Long> {
    @Query("select t from TimeSlot t" +
            " where t.appointmentSchedule.id= :scheduleId")
    List<TimeSlot> getAllTimeSlots(@Param("scheduleId") Long scheduleId);

    List<TimeSlot> findByStatusAndBlockedUntilBefore(SlotStatus slotStatus, LocalDateTime now);

    boolean existsByAppointmentScheduleDoctorAndAppointmentScheduleDateAndTime(
            Doctor doctor, LocalDate date, LocalTime time);

    @Query("select t from TimeSlot t where " +
            "t.status = :status " +
            "and ( (t.appointmentSchedule.date < :today) " +
            "or (t.appointmentSchedule.date = :today and t.time < :now) )")
    List<TimeSlot> findExpiredSlotsByStatusAndDateAndTime
            (@Param("status") SlotStatus slotStatus,
             @Param("today") LocalDate today,
             @Param("now") LocalTime now);
}
