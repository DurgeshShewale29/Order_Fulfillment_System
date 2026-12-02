import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { WarehouseService, Warehouse } from '../../services/warehouse.service';
import { AuthService } from '../../services/auth.service';
import { FormDialogComponent, FormDialogData, FormField } from '../shared/form-dialog/form-dialog.component';

@Component({
  selector: 'app-warehouse-list',
  standalone: true,
  imports: [CommonModule, MatTableModule],
  templateUrl: './warehouse-list.component.html',
  styleUrls: ['../customer-list/customer-list.component.scss']
})
export class WarehouseListComponent implements OnInit {
  displayedColumns: string[] = ['id', 'name', 'location', 'actions'];
  warehouses: Warehouse[] = [];

  private fields: FormField[] = [
    { key: 'name', label: 'Name', required: true, maxLength: 255 },
    { key: 'location', label: 'Location', maxLength: 255 }
  ];

  constructor(
    private warehouseService: WarehouseService,
    private authService: AuthService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit() {
    this.loadWarehouses();
  }

  /** The backend only lets ADMIN create or edit warehouses. */
  get canManage(): boolean {
    return this.authService.isAdmin();
  }

  loadWarehouses() {
    this.warehouseService.getAllWarehouses().subscribe({
      next: (data) => this.warehouses = data,
      error: (err) => console.error('Failed to load warehouses', err)
    });
  }

  /** Opens the form to add a warehouse, or to edit the given one. */
  openForm(warehouse?: Warehouse) {
    const data: FormDialogData = {
      title: warehouse ? `Edit ${warehouse.name}` : 'Add warehouse',
      submitLabel: warehouse ? 'Save changes' : 'Create warehouse',
      fields: this.fields,
      value: warehouse ? { ...warehouse } : undefined,
      save: value => warehouse ? this.warehouseService.updateWarehouse(warehouse.id, value) : this.warehouseService.createWarehouse(value)
    };

    this.dialog
      .open(FormDialogComponent, { width: '480px', data })
      .afterClosed()
      .subscribe(saved => {
        if (!saved) return;
        this.snackBar.open(warehouse ? 'Warehouse updated' : 'Warehouse created', 'Close', { duration: 3000 });
        this.loadWarehouses();
      });
  }
}
