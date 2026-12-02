import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Validators } from '@angular/forms';
import { CustomerService, Customer } from '../../services/customer.service';
import { AuthService } from '../../services/auth.service';
import { FormDialogComponent, FormDialogData, FormField } from '../shared/form-dialog/form-dialog.component';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [CommonModule, MatTableModule],
  templateUrl: './customer-list.component.html',
  styleUrls: ['./customer-list.component.scss']
})
export class CustomerListComponent implements OnInit {
  displayedColumns: string[] = ['id', 'name', 'email', 'phone', 'actions'];
  customers: Customer[] = [];

  private fields: FormField[] = [
    { key: 'name', label: 'Name', required: true, maxLength: 255 },
    { key: 'email', label: 'Email', required: true, maxLength: 255, validators: [Validators.email] },
    { key: 'phone', label: 'Phone', maxLength: 255 },
    { key: 'address', label: 'Address', type: 'textarea', maxLength: 255 }
  ];

  constructor(
    private customerService: CustomerService,
    private authService: AuthService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit() {
    this.loadCustomers();
  }

  /** Customer records are maintained by ADMIN and STAFF. */
  get canManage(): boolean {
    return this.authService.isStaff();
  }

  loadCustomers() {
    this.customerService.getAllCustomers().subscribe({
      next: (data) => this.customers = data,
      error: (err) => console.error('Failed to load customers', err)
    });
  }

  /** Opens the form to add a customer, or to edit the given one. */
  openForm(customer?: Customer) {
    const data: FormDialogData = {
      title: customer ? `Edit ${customer.name}` : 'Add customer',
      submitLabel: customer ? 'Save changes' : 'Create customer',
      fields: this.fields,
      value: customer ? { ...customer } : undefined,
      save: value => customer ? this.customerService.updateCustomer(customer.id, value) : this.customerService.createCustomer(value)
    };

    this.dialog
      .open(FormDialogComponent, { width: '480px', data })
      .afterClosed()
      .subscribe(saved => {
        if (!saved) return;
        this.snackBar.open(customer ? 'Customer updated' : 'Customer created', 'Close', { duration: 3000 });
        this.loadCustomers();
      });
  }
}
