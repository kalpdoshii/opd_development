export type Gender = 'FEMALE' | 'MALE' | 'OTHER';
export type WorkspaceView = 'dashboard' | 'patients' | 'appointments' | 'consultations';

export interface Patient {
  id: number;
  name: string;
  gender: Gender;
  age: number;
  phoneNumber: string;
}

export interface PatientRequest {
  name: string;
  gender: Gender;
  age: number;
  phoneNumber: string;
}

export interface Appointment {
  id: number;
  patientId: number;
  patientName: string;
  patientPhoneNumber: string;
  doctorName: string;
  appointmentDateTime: string;
}

export interface AppointmentRequest {
  patientId: number;
  doctorName: string;
  appointmentDateTime: string;
}

export interface Consultation {
  id: number;
  appointmentId: number;
  patientId: number;
  patientName: string;
  doctorName: string;
  appointmentDateTime: string;
  bloodPressure: string;
  temperature: number;
  notes: string;
  completedAt: string;
}

export interface ConsultationRequest {
  appointmentId: number;
  bloodPressure: string;
  temperature: number;
  notes: string;
}
