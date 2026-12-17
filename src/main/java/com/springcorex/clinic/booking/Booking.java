package com.springcorex.clinic.booking;

import com.springcorex.clinic.patient.Patient;
import com.springcorex.clinic.slot.Slot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "booking",
        uniqueConstraints = @UniqueConstraint(columnNames = {"patient_id", "idempotency_key"}))
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "slot_id")
    private Slot slot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private BookingStatus status = BookingStatus.BOOKED;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private BookingSource source;

    @Column(name = "active_slot_id", unique = true)
    private Long activeSlotId;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}