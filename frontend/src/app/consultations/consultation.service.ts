import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../core/api-url';
import { Consultation, ConsultationRequest } from '../core/models';

@Injectable({ providedIn: 'root' })
export class ConsultationService {
  private readonly http = inject(HttpClient);

  completeConsultation(request: ConsultationRequest): Observable<Consultation> {
    return this.http.post<Consultation>(`${API_URL}/consultations`, request);
  }

  getPatientConsultations(patientId: number): Observable<Consultation[]> {
    return this.http.get<Consultation[]>(`${API_URL}/consultations/patient/${patientId}`);
  }
}
