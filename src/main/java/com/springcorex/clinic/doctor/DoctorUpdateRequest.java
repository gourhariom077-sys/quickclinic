package com.springcorex.clinic.doctor;

import jakarta.validation.constraints.NotBlank;

public record DoctorUpdateRequest(@NotBlank String name,
                                  @NotBlank String specialization) {
}
