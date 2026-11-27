package com.opd.management.controller;

import com.opd.management.dto.ConsultationRequest;
import com.opd.management.dto.ConsultationResponse;
import com.opd.management.service.ConsultationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    public ResponseEntity<ConsultationResponse> complete(@Valid @RequestBody ConsultationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationService.complete(request));
    }

    @GetMapping("/patient/{patientId}")
    public List<ConsultationResponse> findByPatient(@PathVariable Long patientId) {
        return consultationService.findByPatient(patientId);
    }

    @GetMapping("/appointment/{appointmentId}")
    public ConsultationResponse findByAppointment(@PathVariable Long appointmentId) {
        return consultationService.findByAppointment(appointmentId);
    }
}
