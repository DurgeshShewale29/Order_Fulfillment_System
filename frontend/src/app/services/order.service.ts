import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

export interface OrderItem {
  id?: number;
  productId: number;
  productName?: string;
  quantity: number;
  priceAtOrderTime?: number;
}

export interface Order {
  id: number;
  orderNumber: string;
  customerId: number;
  customerName: string;
  status: string;
  totalAmount: number;
  createdAt: string;
  shippingAddress?: string;
  cancellationReason?: string;
  items: OrderItem[];
}

export interface OrderCreateRequest {
  customerId: number;
  items: OrderItem[];
  shippingAddress: string;
}

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private apiUrl = `${environment.apiUrl}/orders`;

  constructor(private http: HttpClient) { }

  /** `sort` uses Spring's format, e.g. `createdAt,desc`. */
  getOrders(page = 0, size = 10, customerId?: number, status?: string, sort?: string): Observable<any> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (customerId) params = params.set('customerId', customerId.toString());
    if (status) params = params.set('status', status);
    if (sort) params = params.set('sort', sort);

    return this.http.get<any>(this.apiUrl, { params });
  }

  getOrder(id: number): Observable<Order> {
    return this.http.get<Order>(`${this.apiUrl}/${id}`);
  }

  createOrder(order: OrderCreateRequest): Observable<Order> {
    return this.http.post<Order>(this.apiUrl, order);
  }

  updateOrderStatus(id: number, status: string): Observable<Order> {
    return this.http.put<Order>(`${this.apiUrl}/${id}/status`, null, {
      params: new HttpParams().set('status', status)
    });
  }

  cancelOrder(id: number, reason: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/${id}/cancel`, null, {
      params: new HttpParams().set('reason', reason)
    });
  }
}
