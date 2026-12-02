import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';

export interface CreateShipmentDialogData {
  orderNumber: string;
}

export interface ShipmentFormResult {
  carrier: string;
  trackingNumber: string;
}

@Component({
  selector: 'app-create-shipment-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule],
  templateUrl: './create-shipment-dialog.component.html',
  styleUrl: './create-shipment-dialog.component.scss'
})
export class CreateShipmentDialogComponent {
  form: FormGroup;

  constructor(
    private fb: FormBuilder,
    private dialogRef: MatDialogRef<CreateShipmentDialogComponent, ShipmentFormResult>,
    @Inject(MAT_DIALOG_DATA) public data: CreateShipmentDialogData
  ) {
    this.form = this.fb.group({
      carrier: ['', [Validators.required, Validators.maxLength(100)]],
      trackingNumber: ['', [Validators.required, Validators.maxLength(100)]]
    });
  }

  submit() {
    if (this.form.valid) {
      this.dialogRef.close(this.form.value as ShipmentFormResult);
    }
  }
}
