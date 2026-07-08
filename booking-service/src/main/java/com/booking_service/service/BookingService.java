package com.booking_service.service;


import com.booking_service.client.DoctorClient;
import com.booking_service.client.PatientClient;

import com.booking_service.client.PaymentClient;
import com.booking_service.dto.Doctor;
import com.booking_service.dto.Patient;
import com.booking_service.entity.Booking;
import com.booking_service.enums.BookingStatus;
import com.booking_service.enums.PaymentStatus;
import com.booking_service.enums.StatusResponse;
import com.booking_service.exception.*;
import com.booking_service.repository.BookingRepository;
import com.booking_service.requestDto.*;
import com.booking_service.requestDto.BookingConfirmationRequestDto;
import com.booking_service.responseDto.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class BookingService {
    private final PatientClient patientClient;
    private final DoctorClient doctorClient;

    private final BookingRepository bookingRepository;
    private final PaymentClient paymentClient;
    public BookingService(PatientClient patientClient, DoctorClient doctorClient,
                          BookingRepository bookingRepository, PaymentClient paymentClient) {
        this.patientClient = patientClient;
        this.doctorClient = doctorClient;
        this.bookingRepository = bookingRepository;
        this.paymentClient=paymentClient;
    }

    @Transactional
    public SlotReservationResponseDto reserveSlot(BookingRequestDto requestDto, Long userId){

        Patient patient=patientClient.getByUserId(userId);



        if (patient == null || requestDto.getDoctorId() == null) {
            throw new InvalidBookingDataException("Patient ID and Doctor ID are required");
        }

        if (requestDto.getAppointmentDate() == null) {
            throw new InvalidBookingDataException("Appointment date is required");
        }

        if (requestDto.getTimeSlot() == null) {
            throw new InvalidBookingDataException("Time slot is required");
        }

        Long doctorId= requestDto.getDoctorId();
        LocalDate appointmentDate= requestDto.getAppointmentDate();
        LocalTime timeSlot= requestDto.getTimeSlot();


        BookingServiceDoctorResponseDto doctor=doctorClient.getDoctorById(doctorId);
        AppointmentAndSlotStatusReserveDto reserveDto=
                new AppointmentAndSlotStatusReserveDto(doctorId,appointmentDate,timeSlot);



        SlotReservationResponseDto reserveResponse = doctorClient.reserveSlot(reserveDto);
        Booking booking = new Booking();
        booking.setDoctorId(doctorId);
        booking.setDoctorName(doctor.getDoctorName());
        booking.setClinicName(doctor.getClinicName());
        booking.setAmount(doctor.getAmount());
        booking.setAddress(doctor.getAddress());
        booking.setPatientId(patient.getPatientId());
        booking.setPatientName(patient.getPatientName());
        booking.setDate(appointmentDate);
        booking.setTime(timeSlot);
        booking.setStatus(BookingStatus.PAYMENT_PENDING);
        booking.setReservationId(reserveResponse.getReservationId());
        bookingRepository.save(booking);

        CreatePaymentRequestDto paymentRequestDto = new CreatePaymentRequestDto();
        paymentRequestDto.setBookingId(booking.getId());
        paymentRequestDto.setAmount(booking.getAmount());
        paymentRequestDto.setPatientId(booking.getPatientId());
        paymentRequestDto.setCurrency(doctor.getCurrency().toString());
        try {
            PaymentResponseDto paymentResponse = paymentClient.createPayment(paymentRequestDto);

            reserveResponse.setBookingId(booking.getId());
            reserveResponse.setPaymentResponseDto(paymentResponse);
        }catch(Exception ex){
            booking.setStatus(BookingStatus.FAILED);
            bookingRepository.save(booking);
            AppointmentStatusConfirmOrReleaseDto releaseDto= new AppointmentStatusConfirmOrReleaseDto();
            releaseDto.setAppointmentDate(booking.getDate());
            releaseDto.setSlotTime(booking.getTime());
            releaseDto.setReservationId(booking.getReservationId());
            releaseDto.setDoctorId(booking.getDoctorId());
            releaseDto.setBookingId(booking.getId());
            doctorClient.releaseSlot(releaseDto);
            throw ex;
        }
    return reserveResponse;
    }

    @Transactional
    public SlotConfirmOrReleaseResponseDto confirmSlot(BookingConfirmationRequestDto requestDto){
        Booking booking=bookingRepository.findById(requestDto.getBookingId()).orElseThrow(
                ()-> new InvalidBookingDataException("Booking ID does not match")
        );
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new InvalidBookingDataException("Booking already confirmed");
        }
        if(booking.getReservationId() == null ) {
            throw new ReservationIdMismatchException("Reservation data mismatch");
        }
        AppointmentStatusConfirmOrReleaseDto internalRequestDto = new AppointmentStatusConfirmOrReleaseDto();



            internalRequestDto.setAppointmentDate(booking.getDate());
            internalRequestDto.setSlotTime(booking.getTime());
            internalRequestDto.setDoctorId(booking.getDoctorId());
            internalRequestDto.setReservationId(booking.getReservationId());
            internalRequestDto.setBookingId(booking.getId());

        try {
            System.out.println("Booking confirm started");

            System.out.println("Before doctor confirm");
            SlotConfirmOrReleaseResponseDto responseDto =
                    doctorClient.confirmSlot(internalRequestDto);

            System.out.println("After doctor confirm");


            if (responseDto.getStatus() != StatusResponse.CONFIRMED) {
                throw new SlotConfirmationFailedException("Doctor slot confirmation failed");
            }
            booking.setStatus(BookingStatus.CONFIRMED);

            System.out.println("Booking confirm completed");
            bookingRepository.save(booking);
            return responseDto;
        }catch(Exception ex) {
            doctorClient.releaseSlot(internalRequestDto);
            booking.setStatus(BookingStatus.FAILED);
            bookingRepository.save(booking);

            throw ex;
        }
    }

    public List<FetchBookingDetailsDto> getPatientBookingDetails(Long userId){
        Patient patient=patientClient.getByUserId(userId);
        List<Booking> allBookings = bookingRepository.findByPatientId(patient.getPatientId());
        List<FetchBookingDetailsDto> allBookingsResponse= new ArrayList<>();
        if(allBookings.isEmpty()){
            return allBookingsResponse;
        }
        for(Booking booking : allBookings){
            FetchBookingDetailsDto responseDto= new FetchBookingDetailsDto();
            responseDto.setDoctorName(booking.getDoctorName());
            responseDto.setPatientName(booking.getPatientName());
            responseDto.setClinicName(booking.getClinicName());
            responseDto.setScheduleDate(booking.getDate());
            responseDto.setTimeSlot(booking.getTime());
            responseDto.setStatus(booking.getStatus());
            allBookingsResponse.add(responseDto);
        }
        return allBookingsResponse;
    }

    public List<FetchBookingDetailsDto> getAllBookingsDoctor(Long userId){
        Doctor doctor = doctorClient.getByUserId(userId);
        List<Booking> allBookings= bookingRepository.findByDoctorIdAndStatus(doctor.getDoctorId(),BookingStatus.CONFIRMED);
        List<FetchBookingDetailsDto> allBookingsResponse= new ArrayList<>();
        if(allBookings.isEmpty()){
            return allBookingsResponse;
        }
        for(Booking booking : allBookings){
            FetchBookingDetailsDto responseDto = new FetchBookingDetailsDto();
            responseDto.setDoctorName(booking.getDoctorName());
            responseDto.setPatientName(booking.getPatientName());
            responseDto.setClinicName(booking.getClinicName());
            responseDto.setScheduleDate(booking.getDate());
            responseDto.setTimeSlot(booking.getTime());
            responseDto.setStatus(booking.getStatus());
            allBookingsResponse.add(responseDto);
        }
        return allBookingsResponse;

    }

    public BookingResponseDto getBookingDetails(Long bookingId,Long userId){
        Patient patient = patientClient.getByUserId(userId);
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(
                ()-> new BookingNotFoundException("Booking not found for booking id")
        );
        if(!Objects.equals(booking.getPatientId(), patient.getPatientId())){
            throw new UnauthorizedAccessException("Unauthorized access to booking");
        }
        BookingResponseDto responseDto=new BookingResponseDto();
        responseDto.setBookingId(bookingId);
        responseDto.setPatientName(booking.getPatientName());
        responseDto.setDoctorId(booking.getDoctorId());
        responseDto.setDoctorName(booking.getDoctorName());
        responseDto.setAddress(booking.getAddress());
        responseDto.setClinicName(booking.getClinicName());
        responseDto.setAppointmentDate(booking.getDate());
        responseDto.setTimeSlot(booking.getTime());
        responseDto.setAmount(booking.getAmount());
        responseDto.setStatus(booking.getStatus().toString());
        String message;
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            message = "Booking successful";
        } else if (booking.getStatus() == BookingStatus.FAILED) {
            message = "Booking failed";
        } else {
            message = "Payment pending";
        }
        responseDto.setMessage(message);
        return responseDto;
    }

    public void statusUpdate(String reservationId){

        Booking booking = bookingRepository
                .findByReservationId(reservationId).orElseThrow(
                        ()-> new BookingNotFoundException("Booking not found or invalid reservation ID")
                );
        if(booking.getStatus().equals(BookingStatus.CONFIRMED)){
            booking.setStatus(BookingStatus.COMPLETED);
        }
        else if(booking.getStatus().equals(BookingStatus.PAYMENT_PENDING)){
            booking.setStatus(BookingStatus.FAILED);
        }
        bookingRepository.save(booking);
    }


}
