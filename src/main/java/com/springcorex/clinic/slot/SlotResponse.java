package com.springcorex.clinic.slot;

import java.time.LocalDateTime;

public record SlotResponse(Long id, LocalDateTime startTime, LocalDateTime endTime, SlotStatus status) {

    public static SlotResponse from (Slot s){
        return new SlotResponse(s.getId(), s.getStartTime(), s.getEndTime(), s.getStatus());
    }
}
