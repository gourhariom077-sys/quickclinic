package com.springcorex.clinic.booking;

import jakarta.validation.constraints.NotNull;

public record BookingRequest(@NotNull Long slotId, @NotNull Long patientId) {

}
