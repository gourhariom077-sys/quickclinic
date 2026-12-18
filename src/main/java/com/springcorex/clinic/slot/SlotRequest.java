package com.springcorex.clinic.slot;

import jakarta.validation.constraints.NotNull;
import org.springframework.http.ProblemDetail;

import java.time.LocalDateTime;

public record SlotRequest(@NotNull LocalDateTime startTime, @NotNull LocalDateTime endTime){
}
