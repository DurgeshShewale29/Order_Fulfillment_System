import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { WarehouseService, Warehouse } from '../../services/warehouse.service';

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

  constructor(private warehouseService: WarehouseService) {}

  ngOnInit() {
    this.loadWarehouses();
  }

  loadWarehouses() {
    this.warehouseService.getAllWarehouses().subscribe({
      next: (data) => this.warehouses = data,
      error: (err) => console.error('Failed to load warehouses', err)
    });
  }
}
