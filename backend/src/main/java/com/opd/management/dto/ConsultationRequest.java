package com.opd.management.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ConsultationRequest(
        @NotNull Long appointmentId,
        @NotBlank @Size(max = 20) String bloodPressure,
        @NotNull @DecimalMin("30.0") @DecimalMax("45.0") BigDecimal temperature,
        @NotBlank @Size(max = 2000) String notes
) {
}
