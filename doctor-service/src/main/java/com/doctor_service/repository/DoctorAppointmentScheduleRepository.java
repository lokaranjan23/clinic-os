package com.doctor_service.repository;

import com.doctor_service.entity.DoctorAppointmentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public interface DoctorAppointmentScheduleRepository extends JpaRepository<DoctorAppointmentSchedule,Long> {
   @Query("select ds from DoctorAppointmentSchedule ds where ds.doctor.id= :doctorId")
    List<DoctorAppointmentSchedule> getByDoctorId(@Param("doctorId")Long doctorId);

    boolean existsByDate(LocalDate date);
}
