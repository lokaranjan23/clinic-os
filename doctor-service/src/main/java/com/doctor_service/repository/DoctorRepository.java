package com.doctor_service.repository;

import com.doctor_service.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor,Long> {

    @Query("select d from Doctor d " +
            "where d.state.id = :stateId " +
            "and d.city.id = :cityId " +
            "and (:specialization is null " +
            "or lower(d.specialization) = lower(:specialization))" +
            "and (:areaId is null or d.area.id = :areaId) and d.isActive = true")
    List<Doctor> searchDoctors(@Param("stateId") Long stateId, @Param("cityId") Long cityId,
                               @Param("areaId") Long areaId, @Param("specialization") String specialization);


//    @Query("select d from Doctor d" +
//            " where d.email=:email" +
//            " and d.contact=:contact")
    boolean existsByPhone(String phone);

    boolean existsByUserId(Long userId);

    Optional<Doctor> findByUserId(Long userId);

}
