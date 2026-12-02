import { Component, OnInit, ViewChild, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { InventoryService, Inventory } from '../../services/inventory.service';
import { MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { FormDialogComponent, FormDialogData, nonZeroInteger } from '../shared/form-dialog/form-dialog.component';

const LOW_STOCK_THRESHOLD = 10;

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

  constructor(
    private inventoryService: InventoryService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {}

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

  /**
   * Same rule the dashboard uses for its low-stock alert (backend: free units below the threshold):
   * "free" is available minus what open orders have already reserved.
   */
  stockLevel(item: Inventory): { css: string; label: string } {
    const free = item.quantityAvailable - item.reservedQuantity;
    if (free <= 0) return { css: 'out-of-stock', label: 'Out of Stock' };
    if (free < LOW_STOCK_THRESHOLD) return { css: 'low-stock', label: 'Low Stock' };
    return { css: 'in-stock', label: 'In Stock' };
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

  /** Adds or removes stock on one product/warehouse record. */
  adjustStock(item: Inventory) {
    const data: FormDialogData = {
      title: `Adjust stock: ${item.product?.name} (${item.warehouse?.name})`,
      submitLabel: 'Apply adjustment',
      fields: [
        {
          key: 'delta',
          label: `Change in quantity (currently ${item.quantityAvailable}; use a negative number to remove stock)`,
          type: 'number',
          required: true,
          step: 1,
          validators: [nonZeroInteger]
        },
        { key: 'reason', label: 'Reason', required: true, maxLength: 255, placeholder: 'e.g. Stock count correction' }
      ],
      save: value => this.inventoryService.adjustInventory(item.id, value['delta'], value['reason'])
    };

    this.dialog
      .open(FormDialogComponent, { width: '480px', data })
      .afterClosed()
      .subscribe(saved => {
        if (!saved) return;
        this.snackBar.open('Stock adjusted', 'Close', { duration: 3000 });
        this.loadInventory();
      });
  }
}
