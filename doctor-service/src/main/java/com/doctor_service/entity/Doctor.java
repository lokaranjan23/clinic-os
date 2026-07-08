package com.doctor_service.entity;


import com.doctor_service.enums.Currency;
import com.doctor_service.enums.Gender;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "doctor")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;



    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "phone", nullable = false,unique = true)
    private String phone;

    @Column(name="gender", nullable=false)
    private Gender gender;

    @Column(name="email",nullable=false)
    private String email;

    @Column(name = "specialization", nullable = false)
    private String specialization;

    @Column(name = "qualification",nullable = false)
    private String qualification;

    @Column(name = "user_id",nullable = false)
    private Long userId;




    @Column(name = "experience", nullable = false)
    private int experience;

    @Column(name = "url", nullable = false, length = 2000)
    private String url;

    @ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name = "state_id",nullable = false)
    private State state;

    @ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id",nullable = false)
    private City city;



    @Column(name = "address", nullable = false, length = 1000)
    private String address;

    @ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id",nullable = false)
    private Area area;


    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL)
    private List<DoctorAppointmentSchedule> appointmentSchedules;

    @Column(name = "clinic_name", nullable = false)
    private String clinicName;

    @Column(name = "amount", nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column()
    private Currency currency;

    @Column(name="is_active", nullable = false)
    private Boolean isActive=true;

    @Column(name="is_deleted",nullable=false)
    private Boolean isDeleted=false;

    @CreationTimestamp
    @Column(name="created_at",nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name="updated_at")
    private LocalDateTime updatedAt;

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean getActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    public String getClinicName() {
        return clinicName;
    }

    public void setClinicName(String clinicName) {
        this.clinicName = clinicName;
    }

    public List<DoctorAppointmentSchedule> getAppointmentSchedules() {
        return appointmentSchedules;
    }

    public void setAppointmentSchedules(List<DoctorAppointmentSchedule> appointmentSchedules) {
        this.appointmentSchedules = appointmentSchedules;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getDeleted() {
        return isDeleted;
    }

    public void setDeleted(Boolean deleted) {
        isDeleted = deleted;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}