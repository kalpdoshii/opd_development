package com.opd.management.dto;

import com.opd.management.entity.Consultation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConsultationResponse(
        Long id,
        Long appointmentId,
        Long patientId,
        String patientName,
        String doctorName,
        LocalDateTime appointmentDateTime,
        String bloodPressure,
        BigDecimal temperature,
        String notes,
        LocalDateTime completedAt
) {

    public static ConsultationResponse from(Consultation consultation) {
        var appointment = consultation.getAppointment();
        return new ConsultationResponse(
                consultation.getId(),
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getName(),
                appointment.getDoctorName(),
                appointment.getAppointmentDateTime(),
                consultation.getBloodPressure(),
                consultation.getTemperature(),
                consultation.getNotes(),
                consultation.getCompletedAt()
        );
    }
}
