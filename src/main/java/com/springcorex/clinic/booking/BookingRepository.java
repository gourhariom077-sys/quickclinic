package com.springcorex.clinic.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {


    Optional<Booking> findByPatientIdAndIdempotencyKey(Long patientId, String idempotencyKey);
}
