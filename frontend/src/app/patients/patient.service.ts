import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../core/api-url';
import { Patient, PatientRequest } from '../core/models';

@Injectable({ providedIn: 'root' })
export class PatientService {
  private readonly http = inject(HttpClient);

  getPatients(search = ''): Observable<Patient[]> {
    const query = search.trim();
    const params = query ? new HttpParams().set('search', query) : new HttpParams();
    return this.http.get<Patient[]>(`${API_URL}/patients`, { params });
  }

  createPatient(request: PatientRequest): Observable<Patient> {
    return this.http.post<Patient>(`${API_URL}/patients`, request);
  }
}
