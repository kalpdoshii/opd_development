import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, output } from '@angular/core';
import { forkJoin } from 'rxjs';
import { getErrorMessage } from '../core/api-error';
import { Appointment, WorkspaceView } from '../core/models';
import { AppointmentService } from '../appointments/appointment.service';
import { PatientService } from '../patients/patient.service';

type DashboardDestination = Exclude<WorkspaceView, 'dashboard'>;

@Component({
  selector: 'app-dashboard',
  imports: [DatePipe],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css',
})
export class DashboardComponent implements OnInit {
  private readonly appointmentService = inject(AppointmentService);
  private readonly patientService = inject(PatientService);

  protected readonly navigateTo = output<DashboardDestination>();
  protected patientCount = 0;
  protected todayAppointments: Appointment[] = [];
  protected pendingConsultationCount = 0;
  protected loading = true;
  protected errorMessage = '';

  ngOnInit(): void {
    this.refresh();
  }

  protected refresh(): void {
    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      patients: this.patientService.getPatients(),
      todayAppointments: this.appointmentService.getTodayAppointments(),
      availableAppointments: this.appointmentService.getAvailableAppointments(),
    }).subscribe({
      next: ({ patients, todayAppointments, availableAppointments }) => {
        this.patientCount = patients.length;
        this.todayAppointments = todayAppointments;
        this.pendingConsultationCount = availableAppointments.length;
        this.loading = false;
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.loading = false;
      },
    });
  }
}
