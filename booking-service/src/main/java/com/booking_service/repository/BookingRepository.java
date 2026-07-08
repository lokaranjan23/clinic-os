package com.booking_service.repository;

import com.booking_service.entity.Booking;
import com.booking_service.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByPatientId(Long patientId);

    List<Booking> findByDoctorIdAndStatus(Long doctorId, BookingStatus status);
    Optional<Booking> findByReservationId(String reservationId);
}
