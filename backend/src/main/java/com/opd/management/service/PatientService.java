package com.opd.management.service;

import com.opd.management.dto.PatientRequest;
import com.opd.management.dto.PatientResponse;
import com.opd.management.entity.Patient;
import com.opd.management.exception.ResourceNotFoundException;
import com.opd.management.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public PatientResponse create(PatientRequest request) {
        Patient patient = new Patient(request.name().trim(), request.gender(), request.age(),
                request.phoneNumber().trim());
        return PatientResponse.from(patientRepository.save(patient));
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> findAll(String search) {
        List<Patient> patients = search == null || search.isBlank()
                ? patientRepository.findAll()
                : patientRepository.findByNameContainingIgnoreCaseOrPhoneNumberContaining(search.trim(), search.trim());
        return patients.stream().map(PatientResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PatientResponse findById(Long id) {
        return PatientResponse.from(getPatient(id));
    }

    public PatientResponse update(Long id, PatientRequest request) {
        Patient patient = getPatient(id);
        patient.update(request.name().trim(), request.gender(), request.age(), request.phoneNumber().trim());
        return PatientResponse.from(patientRepository.save(patient));
    }

    public void delete(Long id) {
        patientRepository.delete(getPatient(id));
    }

    private Patient getPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + id));
    }
}
