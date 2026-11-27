package com.opd.management.service;

import com.opd.management.dto.ConsultationRequest;
import com.opd.management.dto.ConsultationResponse;
import com.opd.management.entity.Consultation;
import com.opd.management.exception.ConflictException;
import com.opd.management.exception.ResourceNotFoundException;
import com.opd.management.repository.AppointmentRepository;
import com.opd.management.repository.ConsultationRepository;
import com.opd.management.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    public ConsultationService(ConsultationRepository consultationRepository,
                               AppointmentRepository appointmentRepository,
                               PatientRepository patientRepository) {
        this.consultationRepository = consultationRepository;
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }

    public ConsultationResponse complete(ConsultationRequest request) {
        var appointment = appointmentRepository.findById(request.appointmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Appointment not found: " + request.appointmentId()));
        if (consultationRepository.existsByAppointment_Id(appointment.getId())) {
            throw new ConflictException("This appointment already has a completed consultation");
        }
        Consultation consultation = new Consultation(appointment, request.bloodPressure().trim(),
                request.temperature(), request.notes().trim(), LocalDateTime.now());
        return ConsultationResponse.from(consultationRepository.save(consultation));
    }

    @Transactional(readOnly = true)
    public List<ConsultationResponse> findByPatient(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found: " + patientId);
        }
        return consultationRepository.findByAppointment_Patient_IdOrderByCompletedAtDesc(patientId)
                .stream().map(ConsultationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ConsultationResponse findByAppointment(Long appointmentId) {
        return consultationRepository.findByAppointment_Id(appointmentId)
                .map(ConsultationResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Completed consultation not found for appointment: " + appointmentId));
    }
}
