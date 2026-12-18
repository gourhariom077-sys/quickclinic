package com.springcorex.clinic.audit;

import com.springcorex.clinic.booking.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {

}
