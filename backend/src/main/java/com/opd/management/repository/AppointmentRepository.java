package com.opd.management.repository;

import com.opd.management.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanOrderByAppointmentDateTimeAsc(
            LocalDateTime start, LocalDateTime end);

    List<Appointment> findByConsultationIsNullOrderByAppointmentDateTimeAsc();
}
