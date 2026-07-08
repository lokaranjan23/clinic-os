package com.patient_service.service;

import com.patient_service.client.AuthClient;
import com.patient_service.entity.Area;
import com.patient_service.entity.City;
import com.patient_service.entity.Patient;
import com.patient_service.entity.State;
import com.patient_service.exception.*;
import com.patient_service.repository.AreaRepository;
import com.patient_service.repository.CityRepository;
import com.patient_service.repository.PatientRepository;
import com.patient_service.repository.StateRepository;
import com.patient_service.requestDto.PatientCreationRequestDto;
import com.patient_service.requestDto.PatientUpdateRequestDto;
import com.patient_service.responseDto.PatientBookingResponseDto;
import com.patient_service.responseDto.PatientProfileResponseDto;
import com.patient_service.responseDto.PatientCreationResponseDto;
import com.patient_service.responseDto.PatientUpdateResponseDto;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final AuthClient authClient;
    private final StateRepository stateRepository;
    private final CityRepository cityRepository;
    private final AreaRepository areaRepository;

    public PatientService(PatientRepository patientRepository,
                          StateRepository stateRepository,
                          CityRepository cityRepository,
                          AreaRepository areaRepository,
                          AuthClient authClient) {
        this.patientRepository = patientRepository;
        this.stateRepository = stateRepository;
        this.cityRepository = cityRepository;
        this.areaRepository = areaRepository;
        this.authClient=authClient;
    }

    public PatientCreationResponseDto createPatient(Long userId, PatientCreationRequestDto creationRequestDto){

        if(patientRepository.findByUserId(userId).isPresent()){
            throw new PatientAlreadyExistsException("Patient profile already exists");
        }

        String email=authClient.getEmailByUserId(userId);

        Patient patient = new Patient();

        patient.setUserId(userId);
        patient.setEmail(email);

        patient.setName(creationRequestDto.getName());
        patient.setDateOfBirth(creationRequestDto.getDateOfBirth());
        patient.setGender(creationRequestDto.getGender());
        patient.setPhone(creationRequestDto.getPhone());
        patient.setAddress(creationRequestDto.getAddress());

        State state= stateRepository.findById(creationRequestDto.getStateId()).orElseThrow(
                ()-> new ResourceNotFoundException("State not found")
        );
        patient.setState(state);

        City city;

        if(creationRequestDto.getCityId() != null){
            city= cityRepository.findById(creationRequestDto.getCityId()).orElseThrow(
                    ()-> new ResourceNotFoundException("City not found")
            );
            if(!city.getState().getId().equals(creationRequestDto.getStateId())){
                throw new InvalidPatientDataException("City does not belong to the state "+patient.getState().getName());
            }
        }else if(creationRequestDto.getOtherCity() != null && !creationRequestDto.getOtherCity().isBlank()){
            String cityName = creationRequestDto.getOtherCity();
            city = cityRepository.findByNameIgnoreCase(cityName).orElseGet(
                    ()-> {
                        City newCity= new City();
                        newCity.setName(cityName);
                        newCity.setState(state);
                        return cityRepository.save(newCity);
                    });
        }else{
            throw new InvalidPatientDataException("City is Required");
        }
        patient.setCity(city);
        
        Area area;
        if(creationRequestDto.getAreaId() != null)
        {
            area = areaRepository.findById(creationRequestDto.getAreaId()).orElseThrow(
                    ()-> new ResourceNotFoundException("Area nto found")
            );
            if(!area.getCity().getId().equals(creationRequestDto.getCityId())){
                throw new InvalidPatientDataException("Area does not belong to city "+patient.getCity().getName());
            }
        } else if (creationRequestDto.getOtherCity() != null) {
            String areaName=creationRequestDto.getOtherArea();

            area = areaRepository.findByNameIgnoreCaseAndCity(areaName, city).orElseGet(
                    ()->{Area newArea=new Area();
                    newArea.setName(areaName);
                    newArea.setCity(city);
                    return areaRepository.save(newArea);
                    });
        }else{
            throw new ResourceNotFoundException("Area is required");
        }
        patient.setArea(area);

        patient.setBloodGroup(creationRequestDto.getBloodGroup());
        patient.setKnownAllergies(creationRequestDto.getKnownAllergies());
        patient.setMedicalHistory(creationRequestDto.getMedicalHistory());

        patient.setEmergencyContactName(creationRequestDto.getEmergencyContactName());
        patient.setEmergencyContactNumber(creationRequestDto.getEmergencyContactNumber());

        patientRepository.save(patient);

        PatientCreationResponseDto responseDto=new PatientCreationResponseDto();
        responseDto.setId(patient.getId());
        responseDto.setName(patient.getName());
        responseDto.setDateOfBirth(patient.getDateOfBirth());
        responseDto.setGender(patient.getGender());
        responseDto.setPhone(patient.getPhone());
        responseDto.setAddress(patient.getAddress());

        responseDto.setAreaName(patient.getArea().getName());
        responseDto.setCityName(patient.getCity().getName());
        responseDto.setStateName(patient.getState().getName());

        responseDto.setBloodGroup(patient.getBloodGroup());
        responseDto.setKnownAllergies(patient.getKnownAllergies());
        responseDto.setMedicalHistory(patient.getMedicalHistory());

        responseDto.setEmergencyContactName(patient.getEmergencyContactName());
        responseDto.setEmergencyContactNumber(patient.getEmergencyContactNumber());

        responseDto.setActive(patient.getActive());
        return responseDto;
    }

    public PatientUpdateResponseDto updatePatient(Long id, Long userId, PatientUpdateRequestDto updateDto){
        Patient patient = patientRepository.findById(id).orElseThrow(
                () -> new PatientNotFoundException("Patient not found with id:" + id)
        );
        if(!userId.equals(patient.getUserId())){
            throw new AccessDeniedException("Access denied");
        }

        patient.setName(updateDto.getName());
        patient.setDateOfBirth(updateDto.getDateOfBirth());
        patient.setGender(updateDto.getGender());
        patient.setPhone(updateDto.getPhone());
        patient.setAddress(updateDto.getAddress());
        State state= stateRepository.findById(updateDto.getStateId()).orElseThrow(
                ()-> new ResourceNotFoundException("State not found")
        );
        patient.setState(state);

        City city;

        if(updateDto.getCityId() != null){
            city= cityRepository.findById(updateDto.getCityId()).orElseThrow(
                    ()-> new ResourceNotFoundException("City not found")
            );
            if(!city.getState().getId().equals(updateDto.getStateId())){
                throw new InvalidPatientDataException("City does not belong to the state "+patient.getState().getName());
            }
        }else if(updateDto.getOtherCity() != null && !updateDto.getOtherCity().isBlank()){
            String cityName = updateDto.getOtherCity();
            city = cityRepository.findByNameIgnoreCase(cityName).orElseGet(
                    ()-> {
                        City newCity= new City();
                        newCity.setName(cityName);
                        newCity.setState(state);
                        return cityRepository.save(newCity);
                    });
        }else{
            throw new InvalidPatientDataException("City is Required");
        }
        patient.setCity(city);

        Area area;
        if(updateDto.getAreaId() != null)
        {
            area = areaRepository.findById(updateDto.getAreaId()).orElseThrow(
                    ()-> new ResourceNotFoundException("Area not found")
            );
            if(!area.getCity().getId().equals(updateDto.getCityId())){
                throw new InvalidPatientDataException("Area does not belong to city "+patient.getCity().getName());
            }
        } else if (updateDto.getOtherCity() != null) {
            String areaName=updateDto.getOtherArea();

            area = areaRepository.findByNameIgnoreCaseAndCity(areaName, city).orElseGet(
                    ()->{Area newArea=new Area();
                        newArea.setName(areaName);
                        newArea.setCity(city);
                        return areaRepository.save(newArea);
                    });
        }else{
            throw new ResourceNotFoundException("Area is required");
        }
        patient.setArea(area);

        patient.setBloodGroup(updateDto.getBloodGroup());
        patient.setKnownAllergies(updateDto.getKnownAllergies());
        patient.setMedicalHistory(updateDto.getMedicalHistory());

        patient.setEmergencyContactName(updateDto.getEmergencyContactName());
        patient.setEmergencyContactNumber(updateDto.getEmergencyContactNumber());

        PatientUpdateResponseDto responseDto=new PatientUpdateResponseDto();
        responseDto.setId(patient.getId());
        responseDto.setEmail(patient.getEmail());
        responseDto.setName(patient.getName());
        responseDto.setDateOfBirth(patient.getDateOfBirth());
        responseDto.setGender(patient.getGender());
        responseDto.setPhone(patient.getPhone());
        responseDto.setAddress(patient.getAddress());

        responseDto.setAreaName(patient.getArea().getName());
        responseDto.setCityName(patient.getCity().getName());
        responseDto.setStateName(patient.getState().getName());

        responseDto.setBloodGroup(patient.getBloodGroup());
        responseDto.setKnownAllergies(patient.getKnownAllergies());
        responseDto.setMedicalHistory(patient.getMedicalHistory());

        responseDto.setEmergencyContactName(patient.getEmergencyContactName());
        responseDto.setEmergencyContactNumber(patient.getEmergencyContactNumber());

        responseDto.setActive(patient.getActive());
        return responseDto;
    }

//for internal methods
    public PatientProfileResponseDto getPatientById(Long id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new PatientNotFoundException("Patient not found with id: " + id));

        if (patient.getDeleted().equals(Boolean.TRUE)) {
            throw new PatientNotFoundException("Patient not found with id: " + id);
        }

        PatientProfileResponseDto responseDto = new PatientProfileResponseDto();

        responseDto.setId(patient.getId());
        responseDto.setName(patient.getName());
        responseDto.setEmail(patient.getEmail());

        responseDto.setDateOfBirth(patient.getDateOfBirth());
        responseDto.setGender(patient.getGender());
        responseDto.setPhone(patient.getPhone());

        responseDto.setAddress(patient.getAddress());
        responseDto.setAreaId(patient.getArea().getId());
        responseDto.setAreaName(patient.getArea().getName());
        responseDto.setCityId(patient.getCity().getId());
        responseDto.setCityName(patient.getCity().getName());
        responseDto.setStateId(patient.getState().getId());
        responseDto.setStateName(patient.getState().getName());

        responseDto.setBloodGroup(patient.getBloodGroup());
        responseDto.setKnownAllergies(patient.getKnownAllergies());
        responseDto.setMedicalHistory(patient.getMedicalHistory());

        responseDto.setEmergencyContactName(patient.getEmergencyContactName());
        responseDto.setEmergencyContactNumber(patient.getEmergencyContactNumber());

        responseDto.setIsActive(patient.getActive());
        responseDto.setCreatedAt(patient.getCreatedAt());
        responseDto.setUpdatedAt(patient.getUpdatedAt());

        return responseDto;
    }

    public PatientProfileResponseDto getMyProfile(Long userId) {

        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new PatientNotFoundException("Patient profile not found"));

        PatientProfileResponseDto responseDto = new PatientProfileResponseDto();

        responseDto.setId(patient.getId());
        responseDto.setName(patient.getName());
        responseDto.setEmail(patient.getEmail());

        responseDto.setDateOfBirth(patient.getDateOfBirth());
        responseDto.setGender(patient.getGender());
        responseDto.setPhone(patient.getPhone());

        responseDto.setAddress(patient.getAddress());
        responseDto.setAreaId(patient.getArea().getId());
        responseDto.setAreaName(patient.getArea().getName());
        responseDto.setCityId(patient.getCity().getId());
        responseDto.setCityName(patient.getCity().getName());
        responseDto.setStateId(patient.getState().getId());
        responseDto.setStateName(patient.getState().getName());

        responseDto.setBloodGroup(patient.getBloodGroup());
        responseDto.setKnownAllergies(patient.getKnownAllergies());
        responseDto.setMedicalHistory(patient.getMedicalHistory());

        responseDto.setEmergencyContactName(patient.getEmergencyContactName());
        responseDto.setEmergencyContactNumber(patient.getEmergencyContactNumber());

        responseDto.setIsActive(patient.getActive());
        responseDto.setCreatedAt(patient.getCreatedAt());
        responseDto.setUpdatedAt(patient.getUpdatedAt());

        return responseDto;
    }

    public PatientBookingResponseDto getByUserId(Long userId){
        Patient patient = patientRepository.findByUserId(userId).orElseThrow(
                ()-> new PatientNotFoundException("Patient not found")
        );
        PatientBookingResponseDto responseDto = new PatientBookingResponseDto();
        responseDto.setPatientId(patient.getId());
        responseDto.setPatientName(patient.getName());
        return responseDto;
    }
}
