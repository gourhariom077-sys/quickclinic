package com.springcorex.clinic.booking;

import com.springcorex.clinic.slot.SlotStatus;

import java.time.LocalDateTime;

public record BookingResponse(Long id, Long slotId, String doctor, LocalDateTime start, String patient, BookingStatus status) {
}
