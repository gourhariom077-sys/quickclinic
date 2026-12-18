package com.springcorex.clinic.slot;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SlotRepository extends JpaRepository<Slot,Long> {


    boolean existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long doctorId, LocalDateTime newEnd, LocalDateTime newStart);

    @Query("select s from Slot s where s.doctor.id = :doctorId "
            + "and s.startTime >= :dayStart and s.startTime < :dayEnd order by s.startTime")
    List<Slot> findForDay(@Param("doctorId") Long doctorId,
                          @Param("dayStart") LocalDateTime dayStart,
                          @Param("dayEnd") LocalDateTime dayEnd);
}
