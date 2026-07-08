package com.doctor_service.service;

import com.doctor_service.client.AuthClient;
import com.doctor_service.client.BookingClient;
import com.doctor_service.entity.*;
import com.doctor_service.enums.SlotStatus;
import com.doctor_service.enums.StatusResponse;
import com.doctor_service.exception.*;
import com.doctor_service.exception.SlotNotFoundException;
import com.doctor_service.repository.*;
import com.doctor_service.requestDto.*;
import com.doctor_service.responseDto.*;
import com.doctor_service.exception.SlotAlreadyBookedException;
import com.doctor_service.exception.SlotNotReservedException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;


@Service
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DoctorAppointmentScheduleRepository doctorAppointmentScheduleRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final BookingClient bookingClient;
    private final AreaRepository areaRepository;
    private final CityRepository cityRepository;
    private final StateRepository stateRepository;
    private final AuthClient authClient;

    public DoctorService(DoctorRepository doctorRepository,
                         DoctorAppointmentScheduleRepository doctorAppointmentScheduleRepository,
                         TimeSlotRepository timeSlotRepository, BookingClient bookingClient,
                         AreaRepository areaRepository,
                         CityRepository cityRepository,
                         StateRepository stateRepository,
                         AuthClient authClient
    ) {
        this.doctorRepository = doctorRepository;
        this.doctorAppointmentScheduleRepository = doctorAppointmentScheduleRepository;
        this.bookingClient = bookingClient;
        this.areaRepository = areaRepository;
        this.cityRepository = cityRepository;
        this.stateRepository = stateRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.authClient = authClient;
    }

    //Doctor registration
    public DoctorCreationResponseDto createDoctor(DoctorCreationRequestDto doctorCreationRequestDto, Long userId) {
        if (doctorRepository.existsByUserId(userId)) {
            throw new DoctorAlreadyExistsException("Profile already exists");
        }
        if (doctorRepository.existsByPhone(doctorCreationRequestDto.getPhone())) {
            throw new DoctorAlreadyExistsException("Mobile number already registered");
        }

        if (doctorCreationRequestDto.getExperience() < 0) {
            throw new InvalidDoctorDataException("Experience cannot be negative");
        }

        String email = authClient.getEmailByUserId(userId);
        Doctor doctor = new Doctor();
        doctor.setName(doctorCreationRequestDto.getName());
        doctor.setUserId(userId);
        doctor.setEmail(email);
        doctor.setSpecialization(doctorCreationRequestDto.getSpecialization());
        doctor.setQualification(doctorCreationRequestDto.getQualification());
        doctor.setPhone(doctorCreationRequestDto.getPhone());
        doctor.setExperience(doctorCreationRequestDto.getExperience());
        doctor.setUrl(doctorCreationRequestDto.getUrl());
        doctor.setAddress(doctorCreationRequestDto.getAddress());
        doctor.setClinicName(doctorCreationRequestDto.getClinicName());
        doctor.setAmount(doctorCreationRequestDto.getAmount());
        doctor.setCurrency(doctorCreationRequestDto.getCurrency());
        doctor.setGender(doctorCreationRequestDto.getGender());
        State state = stateRepository.findById(doctorCreationRequestDto.getStateId())
                .orElseThrow(() -> new ResourceNotFoundException("State not found"));
        doctor.setState(state);

        City city;

        if (doctorCreationRequestDto.getCityId() != null) {
            city = cityRepository.findById(doctorCreationRequestDto.getCityId()).orElseThrow(()
                    -> new ResourceNotFoundException("City not found"));
            if (!city.getState().getId().equals(doctorCreationRequestDto.getStateId())) {
                throw new InvalidDoctorDataException("City does not belong to the state " + doctor.getState().getName());
            }

        } else if (doctorCreationRequestDto.getOtherCity() != null && !doctorCreationRequestDto.getOtherCity().isBlank()) {
            String cityName = doctorCreationRequestDto.getOtherCity().trim();
            city = cityRepository.findByNameIgnoreCase(cityName).orElseGet(
                    () -> {
                        City newCity = new City();
                        newCity.setName(cityName);
                        newCity.setState(state);
                        return cityRepository.save(newCity);
                    });

        } else {
            throw new InvalidDoctorDataException("City is required");
        }

        doctor.setCity(city);

        Area area;
        if (doctorCreationRequestDto.getAreaId() != null) {
            area = areaRepository.findById(doctorCreationRequestDto.getAreaId()).orElseThrow(
                    () -> new ResourceNotFoundException("Area not found")
            );
            if (!area.getCity().getId().equals(doctorCreationRequestDto.getCityId())) {
                throw new InvalidDoctorDataException("Area does not belong to city " + doctor.getCity().getName());
            }
        } else if (doctorCreationRequestDto.getOtherArea() != null && !doctorCreationRequestDto.getOtherArea().isBlank()) {
            String areaName = doctorCreationRequestDto.getOtherArea();
            Optional<Area> existingArea = areaRepository.findByNameIgnoreCaseAndCity(areaName, city);
            if (existingArea.isPresent()) {
                area = existingArea.get();
            } else {
                Area newArea = new Area();
                newArea.setName(areaName);
                newArea.setCity(city);
                area = areaRepository.save(newArea);
            }
        } else {
            throw new InvalidDoctorDataException("Area is required");
        }

        doctor.setArea(area);

        doctorRepository.save(doctor);
        DoctorCreationResponseDto responseDto = new DoctorCreationResponseDto();
        responseDto.setId(doctor.getId());
        responseDto.setName(doctor.getName());
        responseDto.setEmail(email);
        responseDto.setPhone(doctor.getPhone());
        responseDto.setSpecialization(doctor.getSpecialization());
        responseDto.setGender(doctor.getGender());
        responseDto.setRegistrationStatus("Registered Successfully");

        return responseDto;
    }

    //Getting doctor Schedules
    public List<ResponseAppointmentScheduleDto> getSchedulesById(Long id) {
        LocalDate today = LocalDate.now();
        if (doctorRepository.existsById(id)) {
            List<DoctorAppointmentSchedule> schedules = doctorAppointmentScheduleRepository.getByDoctorId(id);
            List<ResponseAppointmentScheduleDto> allSchedules = new ArrayList<>();
            if (schedules.isEmpty()) {
                return allSchedules;
            }
            for (DoctorAppointmentSchedule schedule : schedules) {

                ResponseAppointmentScheduleDto scheduleDto = new ResponseAppointmentScheduleDto();
                if (schedule.getDate().isAfter(today) || schedule.getDate().equals(today)){
                    scheduleDto.setDate(schedule.getDate());
                    List<TimeSlot> timeSlots = schedule.getTimeSlots();
                    List<ResponseTimeSlotDto> allTimeSlots = new ArrayList<>();
                    LocalTime now = LocalTime.now();
                    if (!timeSlots.isEmpty()) {
                        for (TimeSlot timeSlot : timeSlots) {
                            ResponseTimeSlotDto timeSlotDto = new ResponseTimeSlotDto();
                            if (timeSlot.getStatus().equals(SlotStatus.AVAILABLE)) {
                                if (schedule.getDate().equals(today)) {
                                    if (timeSlot.getTime().isAfter(now)) {
                                        timeSlotDto.setTime(timeSlot.getTime());
                                        allTimeSlots.add(timeSlotDto);
                                    }
                                } else if (schedule.getDate().isAfter(today)) {
                                    timeSlotDto.setTime(timeSlot.getTime());
                                    allTimeSlots.add(timeSlotDto);
                                }
                            }
                        }
                        if(!allTimeSlots.isEmpty()) {
                            scheduleDto.setTimeSlots(allTimeSlots);
                            allSchedules.add(scheduleDto);
                        }
                    }

                }


            }
            return allSchedules;
        }

        throw new DoctorNotFoundException("No doctor found with id: " + id);
    }

    @Transactional
    public AddSlotsResponseDto addSlots(AddSlotsRequestDto requestDto, Long userId) {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        Doctor doctor = doctorRepository.findByUserId(userId).orElseThrow(() ->
                new DoctorNotFoundException("Doctor not found"));
        List<DoctorAppointmentScheduleDto> schedulesDto = requestDto.getSchedulesDto();
        List<DoctorAppointmentSchedule> allSchedules = new ArrayList<>();
        int totalSlotsAdded = 0;
        Set<String> uniqueSlots = new HashSet<>();
        if (!schedulesDto.isEmpty()) {
            for (DoctorAppointmentScheduleDto scheduleDto : schedulesDto) {
                DoctorAppointmentSchedule schedule=new DoctorAppointmentSchedule();
                List<TimeSlotDto> timeSlotsDto = scheduleDto.getTimeSlots();
                List<TimeSlot> allTimeSlots = new ArrayList<>();
                boolean hasValidSlots=false;
                if (timeSlotsDto.isEmpty()) {
                    throw new EmptyTimeSlotException("At least one timeslot required for date:"
                            +scheduleDto.getDate());
                }
                if(scheduleDto.getDate().isBefore(today)){
                    continue;
                }
                schedule.setDate(scheduleDto.getDate());
                for (TimeSlotDto timeSlotDto : timeSlotsDto) {
                    String key =
                            scheduleDto.getDate() + "_" +
                                    timeSlotDto.getTime();

                    if (!uniqueSlots.add(key)) {
                        throw new DuplicateSlotFoundException("Duplicate slot found in request: " + key);
                    }
                    LocalTime time = timeSlotDto.getTime();
                    boolean existsByDoctorAndDateAndTime = timeSlotRepository
                            .existsByAppointmentScheduleDoctorAndAppointmentScheduleDateAndTime(doctor,scheduleDto.getDate(),time);
                    if(existsByDoctorAndDateAndTime){
                        continue;
                    }
                    if(scheduleDto.getDate().isEqual(today) && time.isBefore(now)){
                       continue;
                    }
                    TimeSlot timeSlot = new TimeSlot();
                    timeSlot.setTime(time);
                    timeSlot.setAppointmentSchedule(schedule);
                    allTimeSlots.add(timeSlot);
                    hasValidSlots=true;
                    totalSlotsAdded++;
                }
                if(hasValidSlots){
                    schedule.setDoctor(doctor);
                    schedule.setTimeSlots(allTimeSlots);
                    allSchedules.add(schedule);
                }

            }
            doctor.getAppointmentSchedules().addAll(allSchedules);

        }
        return new AddSlotsResponseDto(allSchedules.size(),totalSlotsAdded);
    }
    //Search Doctor Based on specialization and Area
    public List<DoctorSearchResponseDto> searchDoctors( Long stateId, Long cityId,
                                                        Long areaId,String specialization) {

        List<DoctorSearchResponseDto> result = new ArrayList<>();

        //all the doctors will be fetched
        List<Doctor> doctors = doctorRepository.searchDoctors(stateId, cityId, areaId, specialization);
        if (doctors.isEmpty()) {
            return result;
        }
        //in this for loop each doctor will be taken individually, details will be set individually
        for (Doctor doctor : doctors) {
            if (doctor.getActive()) {
                DoctorSearchResponseDto dto = new DoctorSearchResponseDto();
                //Fill the details
                dto.setDoctorId(doctor.getId());
                dto.setName(doctor.getName());
                dto.setExperience(doctor.getExperience());
                dto.setQualification(doctor.getQualification());
                dto.setUrl(doctor.getUrl());
                dto.setSpecialization(doctor.getSpecialization());
                dto.setClinicName(doctor.getClinicName());
                dto.setArea(doctor.getArea() != null ? doctor.getArea().getName() : null);
                dto.setCity(doctor.getCity() != null ? doctor.getCity().getName() : null);
                result.add(dto);
            }
        }
        return result;
    }

    //Get doctor by id
    public BookingServiceDoctorResponseDto getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException("doctor with id:" + id + " not found"));
        if (doctor.getDeleted().equals(Boolean.TRUE)) {
            throw new DoctorNotFoundException("Doctor not found with id: " + id);
        }

        BookingServiceDoctorResponseDto responseDto = new BookingServiceDoctorResponseDto();
        responseDto.setDoctorId(doctor.getId());
        responseDto.setDoctorName(doctor.getName());
        responseDto.setAddress(doctor.getAddress());
        responseDto.setClinicName(doctor.getClinicName());
        responseDto.setAmount(doctor.getAmount());
        responseDto.setCurrency(doctor.getCurrency());
        return responseDto;

    }


    public DoctorProfileResponseDto getProfile(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId).orElseThrow(
                () -> new DoctorNotFoundException("Doctor not found")
        );

        DoctorProfileResponseDto dto = new DoctorProfileResponseDto();
        dto.setId(doctor.getId());
        dto.setName(doctor.getName());
        dto.setPhone(doctor.getPhone());
        dto.setSpecialization(doctor.getSpecialization());
        dto.setQualification(doctor.getQualification());
        dto.setExperience(doctor.getExperience());
        dto.setAddress(doctor.getAddress());
        dto.setGender(doctor.getGender());
        dto.setUrl(doctor.getUrl());
        dto.setAmount(doctor.getAmount());
        dto.setCurrency(doctor.getCurrency());
        dto.setClinicName(doctor.getClinicName());

        dto.setStateName(doctor.getState().getName());

        dto.setCityName(doctor.getCity().getName());

        dto.setAreaName(doctor.getArea().getName());

        List<ResponseAppointmentScheduleDto> appointmentScheduleDtos = new ArrayList<>();
        for (DoctorAppointmentSchedule schedule : doctor.getAppointmentSchedules()) {
            ResponseAppointmentScheduleDto scheduleDto = new ResponseAppointmentScheduleDto();
            LocalDate today = LocalDate.now();
            List<ResponseTimeSlotDto> slotDtos = new ArrayList<>();

            boolean hasValidTimeSlots = false;
            if (schedule.getDate().equals(today)) {

                scheduleDto.setDate(schedule.getDate());
                LocalTime now = LocalTime.now();
                for (TimeSlot slot : schedule.getTimeSlots()) {
                    ResponseTimeSlotDto slotDto = new ResponseTimeSlotDto();
                    if (slot.getTime().isAfter(now)) {
                        slotDto.setTime(slot.getTime());
                        slotDtos.add(slotDto);
                        hasValidTimeSlots = true;
                    }
                }
            } else if (schedule.getDate().isAfter(today)) {
                scheduleDto.setDate(schedule.getDate());
                for (TimeSlot slot : schedule.getTimeSlots()) {
                    ResponseTimeSlotDto slotDto = new ResponseTimeSlotDto();
                    slotDto.setTime(slot.getTime());
                    slotDtos.add(slotDto);
                    hasValidTimeSlots = true;
                }
            }
            scheduleDto.setTimeSlots(slotDtos);
            if (hasValidTimeSlots) {
                appointmentScheduleDtos.add(scheduleDto);
            }
        }
        dto.setAppointmentSchedules(appointmentScheduleDtos);
        return dto;
    }


    public BookingServiceDoctorResponseDto getByUserId(Long userId){
        Doctor doctor = doctorRepository.findByUserId(userId).orElseThrow(
                ()-> new DoctorNotFoundException("Doctor not found")
        );
        BookingServiceDoctorResponseDto responseDto= new BookingServiceDoctorResponseDto();
        responseDto.setDoctorId(doctor.getId());
        responseDto.setDoctorName(doctor.getName());
        responseDto.setClinicName(doctor.getClinicName());
        responseDto.setAddress(doctor.getAddress());
        responseDto.setAmount(doctor.getAmount());
        responseDto.setCurrency(doctor.getCurrency());
        return responseDto;
    }

    public DoctorUpdationResponseDto updateDoctor(Long id, DoctorUpdateRequestDto doctorDto, Long userId) {

        Doctor doctor = doctorRepository.findById(id).orElseThrow(() ->
                new DoctorNotFoundException("Doctor not found with id: " + id));
        if (!doctor.getUserId().equals(userId)) {
            throw new CustomAccessDeniedException("Access not allowed");
        }
        doctor.setName(doctorDto.getName());
        doctor.setSpecialization(doctorDto.getSpecialization());
        doctor.setQualification(doctorDto.getQualification());
        doctor.setExperience(doctorDto.getExperience());
        doctor.setPhone(doctorDto.getPhone());
        doctor.setAmount(doctorDto.getAmount());
        doctor.setGender(doctorDto.getGender());
        doctor.setUrl(doctorDto.getUrl());
        doctor.setClinicName(doctorDto.getClinicName());
        doctor.setAddress(doctorDto.getAddress());
        doctor.setAmount(doctorDto.getAmount());
        doctor.setCurrency(doctorDto.getCurrency());

        State state = stateRepository.findById(doctorDto.getStateId())
                .orElseThrow(() -> new ResourceNotFoundException("State not found"));
        doctor.setState(state);

        City city;
        if (doctorDto.getCityId() != null) {
            city = cityRepository.findById(doctorDto.getCityId()).
                    orElseThrow(() -> new ResourceNotFoundException("State not found"));
            if (!city.getState().getId().equals(doctorDto.getStateId())) {
                throw new InvalidDoctorDataException("City does not belong to State" + doctor.getState().getName());
            }
        } else if (doctorDto.getOtherCity() != null && !doctorDto.getOtherCity().isBlank()) {
            String cityName = doctorDto.getOtherCity();
            Optional<City> existingCity = cityRepository.findByNameIgnoreCase(cityName);
            if (existingCity.isPresent()) {
                city = existingCity.get();
            } else {
                City newCity = new City();
                newCity.setState(state);
                newCity.setName(cityName);
                city = cityRepository.save(newCity);
            }
        } else {
            throw new InvalidDoctorDataException("City not found");
        }
        doctor.setCity(city);


        Area area;
        if (doctorDto.getAreaId() != null) {
            area = areaRepository.findById(doctorDto.getAreaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Area not found"));
            if (!area.getCity().getId().equals(doctorDto.getCityId())) {
                throw new InvalidDoctorDataException("Area does not belong to City" + doctor.getCity().getName());
            }
        } else if (doctorDto.getOtherArea() != null && !doctorDto.getOtherArea().isBlank()) {
            String areaName = doctorDto.getOtherArea();
            area = areaRepository.findByNameIgnoreCaseAndCity(areaName, city).orElseGet(
                    () -> {
                        Area newArea = new Area();
                        newArea.setName(areaName);
                        newArea.setCity(city);
                        return areaRepository.save(newArea);
                    });
        } else {
            throw new InvalidDoctorDataException("Area Not Found");
        }

        doctor.setArea(area);
        doctorRepository.save(doctor);

        DoctorUpdationResponseDto responseDto = new DoctorUpdationResponseDto();
        responseDto.setName(doctor.getName());
        responseDto.setPhone(doctor.getPhone());
        responseDto.setSpecialization(doctor.getSpecialization());
        responseDto.setQualification(doctor.getQualification());
        responseDto.setAreaName(doctor.getArea().getName());
        responseDto.setCityName(doctor.getCity().getName());
        responseDto.setStateName(doctor.getState().getName());
        responseDto.setSpecialization(doctor.getSpecialization());
        responseDto.setAddress(doctor.getAddress());
        responseDto.setAmount(doctor.getAmount());
        responseDto.setCurrency(doctor.getCurrency());
        responseDto.setClinicName(doctor.getClinicName());
        responseDto.setUrl(doctor.getUrl());
        return responseDto;
    }

    public void deactivateDoctor(Long id, Long userId, String role) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new DoctorNotFoundException("Doctor not found with id: " + id));
        if (role.equals("ROLE_ADMIN")) {
            doctor.setActive(false);
            doctor.setDeleted(true);
            doctorRepository.save(doctor);
            return;
        }
        if (doctor.getUserId().equals(userId) && role.equals("ROLE_DOCTOR")) {
            doctor.setActive(false);
            doctor.setDeleted(true);
            doctorRepository.save(doctor);
            return;
        }
        throw new CustomAccessDeniedException("Access Denied");
    }

    public void emailUpdateForDoctorService(Long userId, String email) {
        Doctor doctor = doctorRepository.findByUserId(userId).orElseThrow(() ->
                new DoctorNotFoundException("Doctor not found"));
        doctor.setEmail(email);
        doctorRepository.save(doctor);
    }

    public void activateDoctor(Long id, String role) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new DoctorNotFoundException("Doctor not found with id: " + id));
        if (!role.equals("ROLE_ADMIN")) {
            throw new CustomAccessDeniedException("Access Denied");
        }
        doctor.setActive(true);
        doctor.setDeleted(false);
        doctorRepository.save(doctor);

    }

    @Transactional
    public SlotReservationResponseDto reserveSlot(AppointmentAndSlotStatusReserveDto updateDto) {
        Doctor doctor = doctorRepository.findById(updateDto.getDoctorId()).orElseThrow(
                () -> new DoctorNotFoundException("Doctor not found")
        );
        List<DoctorAppointmentSchedule> schedules = doctor.getAppointmentSchedules();
        if (!schedules.isEmpty()) {
            for (DoctorAppointmentSchedule schedule : schedules) {
                if (schedule.getDate().equals(updateDto.getAppointmentDate())) {
                    List<TimeSlot> timeSlots = schedule.getTimeSlots();
                    if (!timeSlots.isEmpty()) {
                        for (TimeSlot timeSlot : timeSlots) {
                            if (timeSlot.getTime().equals(updateDto.getSlotTime())) {
                                if (timeSlot.getStatus() == SlotStatus.AVAILABLE) {
                                    String reservationId = UUID.randomUUID().toString();
                                    timeSlot.setStatus(SlotStatus.BLOCKED);
                                    timeSlot.setReservationId(reservationId);
                                    timeSlot.setBlockedUntil(LocalDateTime.now().plusMinutes(2));

                                    SlotReservationResponseDto responseDto=new SlotReservationResponseDto();
                                    responseDto.setReservationId(reservationId);
                                    responseDto.setExpiresAt(timeSlot.getBlockedUntil());
                                    return responseDto;
                                } else if (timeSlot.getStatus() == SlotStatus.BLOCKED) {
                                    throw new SlotTemporarilyReservedException("Slot reserved temporarily");
                                }else if(timeSlot.getStatus()==SlotStatus.BOOKED){
                                    throw new SlotAlreadyBookedException("Slot already booked");
                                }
                            }
                        }
                    }
                }
            }
        }
        throw new SlotNotFoundException("Slot not found");
    }

    @Transactional
    public SlotConfirmOrReleaseResponseDto confirmSlot(AppointmentStatusConfirmOrReleaseDto updateDto) {
        Doctor doctor = doctorRepository.findById(updateDto.getDoctorId()).orElseThrow(() ->
                new DoctorNotFoundException("Doctor Not found"));
        List<DoctorAppointmentSchedule> schedules = doctor.getAppointmentSchedules();
        String reservationId=updateDto.getReservationId();
        if (!schedules.isEmpty()) {
            for (DoctorAppointmentSchedule schedule : schedules) {
                if (schedule.getDate().equals(updateDto.getAppointmentDate())) {
                    List<TimeSlot> timeSlots = schedule.getTimeSlots();
                    if (!timeSlots.isEmpty()) {
                        for (TimeSlot timeSlot : timeSlots) {
                            if (timeSlot.getTime().equals(updateDto.getSlotTime())) {
                                if (timeSlot.getStatus() == SlotStatus.BLOCKED) {
                                    if (!Objects.equals(timeSlot.getReservationId(), reservationId)) {
                                        throw new InvalidReservationIdException("Invalid reservationId");
                                    }
                                    timeSlot.setStatus(SlotStatus.BOOKED);
                                    timeSlot.setBlockedUntil(null);
                                    SlotConfirmOrReleaseResponseDto response=new SlotConfirmOrReleaseResponseDto();
                                    response.setStatus(StatusResponse.CONFIRMED);
                                    response.setMessage("Slot Booking confirm");
                                    return response;
                                } else if (timeSlot.getStatus() == SlotStatus.BOOKED) {
                                    throw new com.doctor_service.exception.SlotAlreadyBookedException("Slot already booked");
                                } else if (timeSlot.getStatus() == SlotStatus.AVAILABLE) {
                                    throw new SlotNotReservedException("Slot not reserved yet");
                                }
                            }
                        }
                    }
                }
            }

        }
        throw new SlotNotFoundException("Slot not found");
    }

    @Transactional
    public SlotConfirmOrReleaseResponseDto releaseSlot(AppointmentStatusConfirmOrReleaseDto updateDto){
        Doctor doctor=doctorRepository.findById(updateDto.getDoctorId()).orElseThrow(
                ()->new DoctorNotFoundException("Doctor not found")
        );
        List<DoctorAppointmentSchedule> schedules = doctor.getAppointmentSchedules();
        String reservationId=updateDto.getReservationId();
        if(!schedules.isEmpty()){
            for(DoctorAppointmentSchedule schedule:schedules){
                if(schedule.getDate().equals(updateDto.getAppointmentDate())){
                    List<TimeSlot> timeSlots = schedule.getTimeSlots();
                    if(!timeSlots.isEmpty()){
                        for(TimeSlot timeSlot: timeSlots){
                            if(timeSlot.getTime().equals(updateDto.getSlotTime())){
                                if(timeSlot.getStatus()==SlotStatus.BLOCKED){
                                    if (!Objects.equals(timeSlot.getReservationId(), reservationId)) {
                                        throw new InvalidReservationIdException("Invalid reservationId");
                                    }
                                    timeSlot.setStatus(SlotStatus.AVAILABLE);
                                    timeSlot.setReservationId(null);
                                    timeSlot.setBlockedUntil(null);
                                    SlotConfirmOrReleaseResponseDto response=new SlotConfirmOrReleaseResponseDto();
                                    response.setStatus(StatusResponse.RELEASED);
                                    response.setMessage("Reserved slot released");
                                    return response;
                                }else if(timeSlot.getStatus()==SlotStatus.AVAILABLE){
                                    throw new SlotNotReservedException("Slot not reserved");
                                }else if(timeSlot.getStatus()==SlotStatus.BOOKED){
                                    throw new SlotAlreadyBookedException("Slot already booked");
                                }
                            }
                        }
                    }
                }
            }
        }
        throw new SlotNotFoundException("Slot not found");
    }

    @Transactional
    public void releaseBlockedSlots() {

        List<TimeSlot> expiredSlots =
                timeSlotRepository.findByStatusAndBlockedUntilBefore(
                        SlotStatus.BLOCKED,
                        LocalDateTime.now()
                );

        if(!expiredSlots.isEmpty()) {
            ReservationIdRequestDto requestDto=new ReservationIdRequestDto();
            for (TimeSlot slot : expiredSlots) {
                System.out.println(
                        "1)Reservation ID = " + slot.getReservationId()
                );
                requestDto.setReservationId(slot.getReservationId());
                bookingClient.statusUpdate(requestDto);
                slot.setStatus(SlotStatus.AVAILABLE);
                slot.setBlockedUntil(null);
                slot.setReservationId(null);
            }
        }
    }

    @Transactional
    public void updateSlotStatus(){
        List<TimeSlot> expiredSlots= timeSlotRepository
                .findExpiredSlotsByStatusAndDateAndTime(
                SlotStatus.AVAILABLE,LocalDate.now(),LocalTime.now());

        for(TimeSlot slot:expiredSlots){
                slot.setStatus(SlotStatus.EXPIRED);
        }

        List<TimeSlot> completedSlots= timeSlotRepository
                .findExpiredSlotsByStatusAndDateAndTime(
                        SlotStatus.BOOKED,LocalDate.now(),LocalTime.now());
        if(!completedSlots.isEmpty()) {
            ReservationIdRequestDto requestDto = new ReservationIdRequestDto();

            for (TimeSlot slot : completedSlots) {
                System.out.println(
                        "Reservation ID = " + slot.getReservationId()
                );
                requestDto.setReservationId(slot.getReservationId());
                bookingClient.statusUpdate(requestDto);
                slot.setStatus(SlotStatus.COMPLETED);
            }
        }
    }


}