import { Component, OnInit, ViewChild, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { InventoryService, Inventory } from '../../services/inventory.service';
import { MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource } from '@angular/material/table';

@Component({
  selector: 'app-inventory',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatPaginatorModule, MatSortModule],
  templateUrl: './inventory.component.html',
  styleUrls: ['./inventory.component.scss']
})
export class InventoryComponent implements OnInit, AfterViewInit {
  displayedColumns: string[] = ['sku', 'productName', 'warehouse', 'available', 'reserved', 'status', 'actions'];
  dataSource = new MatTableDataSource<Inventory>();
  loading = true;

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  constructor(private inventoryService: InventoryService) {}

  ngOnInit() {
    this.loadInventory();
  }

  ngAfterViewInit() {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;
    
    // Custom sorting for nested objects
    this.dataSource.sortingDataAccessor = (item, property) => {
      switch(property) {
        case 'sku': return item.product?.sku;
        case 'productName': return item.product?.name;
        case 'warehouse': return item.warehouse?.name;
        case 'available': return item.quantityAvailable;
        case 'reserved': return item.reservedQuantity;
        default: return (item as any)[property];
      }
    };
  }

  loadInventory() {
    this.loading = true;
    this.inventoryService.getInventory().subscribe({
      next: (data) => {
        this.dataSource.data = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }
}
