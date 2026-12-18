package com.springcorex.clinic.slot;

import java.time.LocalDateTime;

public record SlotResponse(Long id, LocalDateTime startTime, LocalDateTime endTime, SlotStatus status) {
}
