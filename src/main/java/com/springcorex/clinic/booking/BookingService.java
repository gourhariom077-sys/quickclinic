package com.springcorex.clinic.booking;

import com.springcorex.clinic.aop.Audited;
import com.springcorex.clinic.patient.Patient;
import com.springcorex.clinic.patient.PatientRepository;
import com.springcorex.clinic.slot.Slot;
import com.springcorex.clinic.slot.SlotRepository;
import com.springcorex.clinic.slot.SlotStatus;
import com.springcorex.clinic.web.ConflictException;
import com.springcorex.clinic.web.NotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class BookingService {

    private final BookingRepository bookings;
    private final SlotRepository slots;
    private final PatientRepository patients;
    private final Clock clock;

    public BookingService(BookingRepository bookings, SlotRepository slots,
                          PatientRepository patients, Clock clock) {
        this.bookings = bookings;
        this.slots = slots;
        this.patients = patients;
        this.clock = clock;
    }

    @Audited("BOOKING_CREATE")
    @Transactional
    public BookingResponse create(BookingRequest request, String idempotencyKey) {


        if (idempotencyKey != null) {
            Optional<Booking> old = bookings.findByPatientIdAndIdempotencyKey(
                    request.patientId(), idempotencyKey);
            if (old.isPresent()) {
                return toResponse(old.get());
            }
        }


        Patient patient = patients.findById(request.patientId())
                .orElseThrow(() -> new NotFoundException("Patient not found: " + request.patientId()));
        Slot slot = slots.findById(request.slotId())
                .orElseThrow(() -> new NotFoundException("Slot not found: " + request.slotId()));


        if (slot.getStatus() != SlotStatus.FREE) {
            throw new ConflictException("Slot is already booked");
        }


        slot.setStatus(SlotStatus.BOOKED);
        slots.saveAndFlush(slot);

        Booking b = new Booking();
        b.setSlot(slot);
        b.setPatient(patient);
        b.setSource(BookingSource.ONLINE);
        b.setActiveSlotId(slot.getId());
        b.setIdempotencyKey(idempotencyKey);
        b.setCreatedAt(LocalDateTime.now(clock));
        return toResponse(bookings.saveAndFlush(b));
    }

    private BookingResponse toResponse(Booking b) {
        Slot s = b.getSlot();
        return new BookingResponse(b.getId(), s.getId(), s.getDoctor().getName(),
                s.getStartTime(), b.getPatient().getName(), b.getStatus());
    }
}

