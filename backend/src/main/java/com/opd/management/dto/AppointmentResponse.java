package com.opd.management.dto;

import com.opd.management.entity.Appointment;

import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long patientId,
        String patientName,
        String patientPhoneNumber,
        String doctorName,
        LocalDateTime appointmentDateTime
) {

    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getName(),
                appointment.getPatient().getPhoneNumber(),
                appointment.getDoctorName(),
                appointment.getAppointmentDateTime()
        );
    }
}
