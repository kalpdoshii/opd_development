package com.opd.management.service;

import com.opd.management.dto.AppointmentRequest;
import com.opd.management.dto.AppointmentResponse;
import com.opd.management.entity.Appointment;
import com.opd.management.entity.Patient;
import com.opd.management.exception.ResourceNotFoundException;
import com.opd.management.repository.AppointmentRepository;
import com.opd.management.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }

    public AppointmentResponse create(AppointmentRequest request) {
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + request.patientId()));
        Appointment appointment = new Appointment(patient, request.doctorName().trim(),
                request.appointmentDateTime());
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> findAll() {
        return appointmentRepository.findAll().stream().map(AppointmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> findToday() {
        LocalDate today = LocalDate.now();
        return appointmentRepository
                .findByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanOrderByAppointmentDateTimeAsc(
                        today.atStartOfDay(), today.plusDays(1).atStartOfDay())
                .stream().map(AppointmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> findAvailableForConsultation() {
        return appointmentRepository.findByConsultationIsNullOrderByAppointmentDateTimeAsc()
                .stream().map(AppointmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse findById(Long id) {
        return AppointmentResponse.from(getAppointment(id));
    }

    public void delete(Long id) {
        appointmentRepository.delete(getAppointment(id));
    }

    Appointment getAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
    }
}
