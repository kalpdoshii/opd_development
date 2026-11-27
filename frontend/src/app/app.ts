import { DatePipe } from '@angular/common';
import { Component } from '@angular/core';
import { AppointmentComponent } from './appointments/appointment.component';
import { ConsultationComponent } from './consultations/consultation.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { PatientComponent } from './patients/patient.component';
import { WorkspaceView } from './core/models';

@Component({
  selector: 'app-root',
  imports: [DatePipe, DashboardComponent, PatientComponent, AppointmentComponent, ConsultationComponent],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly today = new Date();
  protected activeView: WorkspaceView = 'dashboard';

  protected setView(view: WorkspaceView): void {
    this.activeView = view;
  }
}
