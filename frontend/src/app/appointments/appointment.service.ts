import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../core/api-url';
import { Appointment, AppointmentRequest } from '../core/models';

@Injectable({ providedIn: 'root' })
export class AppointmentService {
  private readonly http = inject(HttpClient);

  getTodayAppointments(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${API_URL}/appointments/today`);
  }

  getAvailableAppointments(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${API_URL}/appointments/available`);
  }

  createAppointment(request: AppointmentRequest): Observable<Appointment> {
    return this.http.post<Appointment>(`${API_URL}/appointments`, request);
  }
}
