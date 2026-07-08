package com.booking_service.dto;


public class Patient {
    private Long patientId;

    private String patientName;


    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long id) {
        this.patientId = id;
    }

}
