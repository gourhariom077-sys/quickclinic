package com.springcorex.clinic.doctor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor,Long> {

    List<Doctor> findBySpecializationIgnoreCase(String specialization);

}
