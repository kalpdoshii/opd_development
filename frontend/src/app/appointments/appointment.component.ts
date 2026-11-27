import { DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Appointment, AppointmentRequest, Patient } from '../core/models';
import { getErrorMessage } from '../core/api-error';
import { AppointmentService } from './appointment.service';
import { PatientService } from '../patients/patient.service';

@Component({
  selector: 'app-appointment-module',
  imports: [DatePipe, ReactiveFormsModule],
  templateUrl: './appointment.component.html',
  styleUrl: './appointment.component.css',
})
export class AppointmentComponent implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly appointmentService = inject(AppointmentService);
  private readonly patientService = inject(PatientService);

  protected readonly appointmentForm = this.formBuilder.nonNullable.group({
    patientId: ['', Validators.required],
    doctorName: ['', [Validators.required, Validators.maxLength(100)]],
    appointmentDateTime: ['', Validators.required],
  });
  protected patients: Patient[] = [];
  protected appointments: Appointment[] = [];
  protected minDateTime = '';
  protected loading = false;
  protected loadingPatients = false;
  protected saving = false;
  protected formErrorMessage = '';
  protected scheduleErrorMessage = '';
  protected successMessage = '';

  ngOnInit(): void {
    this.minDateTime = this.toLocalDateTimeInput(new Date());
    this.loadPatients();
    this.loadTodayAppointments();
  }

  protected loadPatients(): void {
    this.loadingPatients = true;
    this.formErrorMessage = '';
    this.patientService.getPatients().subscribe({
      next: (patients) => {
        this.patients = patients;
        this.loadingPatients = false;
      },
      error: (error: unknown) => {
        this.formErrorMessage = getErrorMessage(error);
        this.loadingPatients = false;
      },
    });
  }

  protected loadTodayAppointments(): void {
    this.loading = true;
    this.scheduleErrorMessage = '';
    this.appointmentService.getTodayAppointments().subscribe({
      next: (appointments) => {
        this.appointments = appointments;
        this.loading = false;
      },
      error: (error: unknown) => {
        this.scheduleErrorMessage = getErrorMessage(error);
        this.loading = false;
      },
    });
  }

  protected submitAppointment(): void {
    this.successMessage = '';
    if (this.appointmentForm.invalid) {
      this.appointmentForm.markAllAsTouched();
      return;
    }

    const value = this.appointmentForm.getRawValue();
    const request: AppointmentRequest = {
      patientId: Number(value.patientId),
      doctorName: value.doctorName.trim(),
      appointmentDateTime: value.appointmentDateTime,
    };

    this.saving = true;
    this.formErrorMessage = '';
    this.appointmentService.createAppointment(request).subscribe({
      next: (appointment) => {
        this.successMessage = `Appointment for ${appointment.patientName} has been booked.`;
        this.appointmentForm.reset({ patientId: '', doctorName: '', appointmentDateTime: '' });
        this.loadTodayAppointments();
        this.saving = false;
      },
      error: (error: unknown) => {
        this.formErrorMessage = getErrorMessage(error);
        this.saving = false;
      },
    });
  }

  private toLocalDateTimeInput(date: Date): string {
    const localDate = new Date(date.getTime() - date.getTimezoneOffset() * 60_000);
    return localDate.toISOString().slice(0, 16);
  }
}
