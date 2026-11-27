import { Component, OnInit, inject } from '@angular/core';
import { LowerCasePipe } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Gender, Patient, PatientRequest } from '../core/models';
import { getErrorMessage } from '../core/api-error';
import { PatientService } from './patient.service';

@Component({
  selector: 'app-patient-module',
  imports: [LowerCasePipe, ReactiveFormsModule],
  templateUrl: './patient.component.html',
  styleUrl: './patient.component.css',
})
export class PatientComponent implements OnInit {
  private readonly patientService = inject(PatientService);

  protected readonly patientForm = new FormGroup({
    name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(100)] }),
    gender: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    age: new FormControl<number | null>(null, [Validators.required, Validators.min(0), Validators.max(130)]),
    phoneNumber: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/^[0-9+()\-\s]{7,20}$/)],
    }),
  });
  protected patients: Patient[] = [];
  protected search = '';
  protected loading = false;
  protected saving = false;
  protected errorMessage = '';
  protected successMessage = '';

  ngOnInit(): void {
    this.loadPatients();
  }

  protected loadPatients(): void {
    this.loading = true;
    this.errorMessage = '';
    this.patientService.getPatients(this.search).subscribe({
      next: (patients) => {
        this.patients = patients;
        this.loading = false;
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.loading = false;
      },
    });
  }

  protected onSearchChange(value: string): void {
    this.search = value;
    this.loadPatients();
  }

  protected submitPatient(): void {
    this.successMessage = '';
    if (this.patientForm.invalid) {
      this.patientForm.markAllAsTouched();
      return;
    }

    const value = this.patientForm.getRawValue();
    if (!this.isGender(value.gender) || value.age === null) {
      return;
    }

    const request: PatientRequest = {
      name: value.name.trim(),
      gender: value.gender,
      age: value.age,
      phoneNumber: value.phoneNumber.trim(),
    };

    this.saving = true;
    this.errorMessage = '';
    this.patientService.createPatient(request).subscribe({
      next: (patient) => {
        this.successMessage = `${patient.name} was registered successfully.`;
        this.patientForm.reset({ name: '', gender: '', age: null, phoneNumber: '' });
        this.search = '';
        this.loadPatients();
        this.saving = false;
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.saving = false;
      },
    });
  }

  private isGender(value: string): value is Gender {
    return value === 'FEMALE' || value === 'MALE' || value === 'OTHER';
  }
}
