import { DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { getErrorMessage } from '../core/api-error';
import { Appointment, Consultation, ConsultationRequest, Patient } from '../core/models';
import { AppointmentService } from '../appointments/appointment.service';
import { PatientService } from '../patients/patient.service';
import { ConsultationService } from './consultation.service';

@Component({
  selector: 'app-consultation-module',
  imports: [DatePipe, ReactiveFormsModule],
  templateUrl: './consultation.component.html',
  styleUrl: './consultation.component.css',
})
export class ConsultationComponent implements OnInit {
  private readonly appointmentService = inject(AppointmentService);
  private readonly patientService = inject(PatientService);
  private readonly consultationService = inject(ConsultationService);

  protected readonly consultationForm = new FormGroup({
    appointmentId: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    bloodPressure: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(20)],
    }),
    temperature: new FormControl<number | null>(null, [
      Validators.required,
      Validators.min(30),
      Validators.max(45),
    ]),
    notes: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(2000)] }),
  });
  protected appointments: Appointment[] = [];
  protected patients: Patient[] = [];
  protected consultations: Consultation[] = [];
  protected selectedPatientId = '';
  protected loadingOptions = false;
  protected loadingRecords = false;
  protected saving = false;
  protected errorMessage = '';
  protected successMessage = '';

  ngOnInit(): void {
    this.loadOptions();
  }

  protected loadOptions(): void {
    this.loadingOptions = true;
    this.errorMessage = '';
    forkJoin({
      appointments: this.appointmentService.getAvailableAppointments(),
      patients: this.patientService.getPatients(),
    }).subscribe({
      next: ({ appointments, patients }) => {
        this.appointments = appointments;
        this.patients = patients;
        this.loadingOptions = false;
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.loadingOptions = false;
      },
    });
  }

  protected onAppointmentChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    const appointment = this.appointments.find((item) => item.id === Number(value));
    if (appointment) {
      this.selectedPatientId = String(appointment.patientId);
      this.loadPatientConsultations();
    }
  }

  protected onPatientChange(event: Event): void {
    this.selectedPatientId = (event.target as HTMLSelectElement).value;
    this.loadPatientConsultations();
  }

  protected loadPatientConsultations(): void {
    if (!this.selectedPatientId) {
      this.consultations = [];
      return;
    }
    this.loadingRecords = true;
    this.errorMessage = '';
    this.consultationService.getPatientConsultations(Number(this.selectedPatientId)).subscribe({
      next: (consultations) => {
        this.consultations = consultations;
        this.loadingRecords = false;
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.loadingRecords = false;
      },
    });
  }

  protected completeConsultation(): void {
    this.successMessage = '';
    if (this.consultationForm.invalid) {
      this.consultationForm.markAllAsTouched();
      return;
    }
    const value = this.consultationForm.getRawValue();
    if (value.temperature === null) {
      return;
    }
    const request: ConsultationRequest = {
      appointmentId: Number(value.appointmentId),
      bloodPressure: value.bloodPressure.trim(),
      temperature: value.temperature,
      notes: value.notes.trim(),
    };
    this.saving = true;
    this.errorMessage = '';
    this.consultationService.completeConsultation(request).subscribe({
      next: (consultation) => {
        this.successMessage = `Consultation for ${consultation.patientName} marked as completed.`;
        this.selectedPatientId = String(consultation.patientId);
        this.consultationForm.reset({
          appointmentId: '',
          bloodPressure: '',
          temperature: null,
          notes: '',
        });
        this.loadOptions();
        this.loadPatientConsultations();
        this.saving = false;
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.saving = false;
      },
    });
  }
}
