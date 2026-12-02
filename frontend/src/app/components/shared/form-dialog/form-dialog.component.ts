import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators
} from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';
import { ErrorToastSuppressor } from '../../../interceptors/error.interceptor';

export interface FormFieldOption {
  label: string;
  value: unknown;
}

export interface FormField {
  key: string;
  label: string;
  type?: 'text' | 'number' | 'textarea' | 'select' | 'checkbox';
  required?: boolean;
  maxLength?: number;
  min?: number;
  step?: number;
  placeholder?: string;
  options?: FormFieldOption[];
  validators?: ValidatorFn[];
}

export interface FormDialogData {
  title: string;
  submitLabel: string;
  fields: FormField[];
  /** Initial values, keyed by field key. Omit for a blank "add" form. */
  value?: Record<string, unknown>;
  /**
   * Performs the save. While it runs the dialog stays open and disables its buttons; if it fails the
   * server's message is shown inside the dialog so nothing the user typed is lost. On success the dialog
   * closes with the saved result. Without save, the dialog just closes with the form values.
   */
  save?: (value: Record<string, any>) => Observable<unknown>;
}

/** A whole number that is not zero (used for stock adjustments). */
export const nonZeroInteger: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const value = control.value;
  if (value === null || value === '' || value === undefined) {
    return null; // "required" handles empty values
  }
  if (!Number.isInteger(Number(value)) || Number(value) === 0) {
    return { nonZeroInteger: true };
  }
  return null;
};

@Component({
  selector: 'app-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule],
  templateUrl: './form-dialog.component.html',
  styleUrl: './form-dialog.component.scss'
})
export class FormDialogComponent {
  form: FormGroup;
  saving = false;
  serverError = '';

  constructor(
    private dialogRef: MatDialogRef<FormDialogComponent, unknown>,
    private toastSuppressor: ErrorToastSuppressor,
    @Inject(MAT_DIALOG_DATA) public data: FormDialogData
  ) {
    const controls: Record<string, FormControl> = {};
    for (const field of data.fields) {
      const validators: ValidatorFn[] = [...(field.validators ?? [])];
      if (field.required) validators.push(Validators.required);
      if (field.maxLength) validators.push(Validators.maxLength(field.maxLength));
      if (field.min !== undefined) validators.push(Validators.min(field.min));

      const initial = data.value?.[field.key] ?? (field.type === 'checkbox' ? false : null);
      controls[field.key] = new FormControl(initial, validators);
    }
    this.form = new FormGroup(controls);
  }

  submit() {
    if (this.saving) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    if (!this.data.save) {
      this.dialogRef.close(value);
      return;
    }

    this.saving = true;
    this.serverError = '';
    this.toastSuppressor.begin();
    this.data.save(value)
      .pipe(finalize(() => {
        this.saving = false;
        this.toastSuppressor.end();
      }))
      .subscribe({
        next: result => this.dialogRef.close(result ?? true),
        error: (err: Error) => this.serverError = err.message
      });
  }

  errorFor(field: FormField): string {
    const errors = this.form.get(field.key)?.errors;
    if (!errors) return '';
    if (errors['required']) return 'This field is required.';
    if (errors['maxlength']) return `Must be at most ${field.maxLength} characters.`;
    if (errors['min']) return `Must be at least ${field.min}.`;
    if (errors['email']) return 'Enter a valid email address.';
    if (errors['nonZeroInteger']) return 'Enter a whole number other than 0.';
    return 'Invalid value.';
  }
}
