import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { Observable } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { OrderService, Order } from '../../services/order.service';
import { ShipmentService } from '../../services/shipment.service';
import { AuthService } from '../../services/auth.service';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSortModule, Sort } from '@angular/material/sort';
import { CreateShipmentDialogComponent } from './create-shipment-dialog/create-shipment-dialog.component';

export type OrderActionKey = 'confirm' | 'pack' | 'ship' | 'deliver' | 'return' | 'cancel';

export interface OrderAction {
  key: OrderActionKey;
  label: string;
}

@Component({
  selector: 'app-orders',
  standalone: true,
  imports: [CommonModule, RouterModule, MatTableModule, MatPaginatorModule, MatSortModule],
  templateUrl: './orders.component.html',
  styleUrls: ['./orders.component.scss']
})
export class OrdersComponent implements OnInit {
  displayedColumns: string[] = ['orderNumber', 'customerName', 'totalAmount', 'status', 'createdAt', 'actions'];
  orders: Order[] = [];
  loading = true;

  // Paging, sorting and filtering are done by the API; the table only shows one page at a time.
  pageIndex = 0;
  pageSize = 10;
  totalOrders = 0;
  sortParam = 'createdAt,desc';
  statusFilter = '';
  readonly statuses = ['PENDING', 'CONFIRMED', 'PACKED', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'RETURNED'];

  /** Order currently being updated; its action buttons are disabled until the request finishes. */
  busyOrderId: number | null = null;

  constructor(
    private orderService: OrderService,
    private shipmentService: ShipmentService,
    private authService: AuthService,
    private dialog: MatDialog
  ) {}

  ngOnInit() {
    this.loadOrders();
  }

  get isStaff(): boolean {
    return this.authService.isStaff();
  }

  /**
   * The actions a user may take on an order right now. Mirrors the backend rules:
   * staff drive the fulfilment steps, and both staff and customers may cancel while
   * the order is still PENDING or CONFIRMED.
   */
  actionsFor(order: Order): OrderAction[] {
    const actions: OrderAction[] = [];

    if (this.isStaff) {
      switch (order.status) {
        case 'PENDING':
          actions.push({ key: 'confirm', label: 'Confirm' });
          break;
        case 'CONFIRMED':
          actions.push({ key: 'pack', label: 'Mark packed' });
          break;
        case 'PACKED':
          actions.push({ key: 'ship', label: 'Ship' });
          break;
        case 'SHIPPED':
          actions.push({ key: 'deliver', label: 'Mark delivered' });
          break;
        case 'DELIVERED':
          actions.push({ key: 'return', label: 'Return' });
          break;
      }
    }

    if (order.status === 'PENDING' || order.status === 'CONFIRMED') {
      actions.push({ key: 'cancel', label: 'Cancel' });
    }

    return actions;
  }

  runAction(order: Order, action: OrderAction) {
    if (this.busyOrderId !== null) {
      return;
    }
    switch (action.key) {
      case 'confirm':
        this.run(order, this.orderService.updateOrderStatus(order.id, 'CONFIRMED'));
        break;
      case 'pack':
        this.run(order, this.orderService.updateOrderStatus(order.id, 'PACKED'));
        break;
      case 'return':
        this.run(order, this.orderService.updateOrderStatus(order.id, 'RETURNED'));
        break;
      case 'cancel':
        this.run(order, this.orderService.cancelOrder(order.id, 'Cancelled from the orders page'));
        break;
      case 'ship':
        this.ship(order);
        break;
      case 'deliver':
        this.deliver(order);
        break;
    }
  }

  private ship(order: Order) {
    this.dialog
      .open(CreateShipmentDialogComponent, { width: '420px', data: { orderNumber: order.orderNumber } })
      .afterClosed()
      .subscribe(result => {
        if (result) {
          this.run(order, this.shipmentService.createShipment(order.id, result.carrier, result.trackingNumber));
        }
      });
  }

  /** Delivery is recorded on the shipment; the backend then marks the order DELIVERED. */
  private deliver(order: Order) {
    this.run(
      order,
      this.shipmentService.getShipmentByOrderId(order.id).pipe(
        switchMap(shipment => this.shipmentService.updateShipmentStatus(shipment.id, 'DELIVERED'))
      )
    );
  }

  private run(order: Order, request: Observable<unknown>) {
    this.busyOrderId = order.id;
    request.subscribe({
      next: () => this.finish(),
      // The error interceptor shows the server's message; just clear the busy state.
      error: () => (this.busyOrderId = null)
    });
  }

  private finish() {
    this.busyOrderId = null;
    this.loadOrders();
  }

  loadOrders() {
    this.loading = true;
    this.orderService
      .getOrders(this.pageIndex, this.pageSize, undefined, this.statusFilter || undefined, this.sortParam)
      .subscribe({
        next: page => {
          this.orders = page.content;
          this.totalOrders = page.totalElements;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
  }

  onPage(event: PageEvent) {
    this.pageIndex = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadOrders();
  }

  onSort(sort: Sort) {
    // The "Customer" column shows a name that lives on the related customer record.
    const property = sort.active === 'customerName' ? 'customer.name' : sort.active;
    this.sortParam = sort.direction ? `${property},${sort.direction}` : 'createdAt,desc';
    this.pageIndex = 0;
    this.loadOrders();
  }

  onStatusFilter(status: string) {
    this.statusFilter = status;
    this.pageIndex = 0;
    this.loadOrders();
  }
}