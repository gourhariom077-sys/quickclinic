package com.springcorex.clinic.slot;

import com.springcorex.clinic.doctor.Doctor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "slot",
        uniqueConstraints = @UniqueConstraint(columnNames = {"doctor_id", "start_time"}))
public class Slot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private SlotStatus status = SlotStatus.FREE;
    @Version
    private Long version;      // optimistic locking
}
