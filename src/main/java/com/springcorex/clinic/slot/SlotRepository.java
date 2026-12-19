package com.springcorex.clinic.slot;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SlotRepository extends JpaRepository<Slot,Long> {


    boolean existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long doctorId, LocalDateTime newEnd, LocalDateTime newStart);

    @Query("select s from Slot s where s.doctor.id = :doctorId and s.status = :status "
            + "and s.startTime >= :from and s.startTime < :to")
    Page<Slot> findByDay(@Param("doctorId") Long doctorId,
                         @Param("status") SlotStatus status,
                         @Param("from") LocalDateTime from,
                         @Param("to") LocalDateTime to,
                         Pageable pageable);
}
