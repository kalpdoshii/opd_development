package com.opd.management.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AppointmentRequest(
        @NotNull Long patientId,
        @NotBlank @Size(max = 100) String doctorName,
        @NotNull @Future LocalDateTime appointmentDateTime
) {
}
