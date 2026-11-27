package com.opd.management.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultations")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, length = 20)
    private String bloodPressure;

    @NotNull
    @DecimalMin("30.0")
    @DecimalMax("45.0")
    @Column(nullable = false, precision = 4, scale = 1)
    private BigDecimal temperature;

    @NotBlank
    @Size(max = 2000)
    @Column(nullable = false, length = 2000)
    private String notes;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime completedAt;

    protected Consultation() {
    }

    public Consultation(Appointment appointment, String bloodPressure, BigDecimal temperature,
                        String notes, LocalDateTime completedAt) {
        this.appointment = appointment;
        this.bloodPressure = bloodPressure;
        this.temperature = temperature;
        this.notes = notes;
        this.completedAt = completedAt;
    }

    public Long getId() {
        return id;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
