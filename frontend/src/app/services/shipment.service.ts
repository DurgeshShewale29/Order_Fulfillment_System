import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

export interface Shipment {
  id: number;
  orderId: number;
  carrier: string;
  trackingNumber: string;
  shippedDate: string;
  deliveryDate?: string;
  shipmentStatus: string;
}

@Injectable({
  providedIn: 'root'
})
export class ShipmentService {
  private apiUrl = `${environment.apiUrl}/shipments`;

  constructor(private http: HttpClient) { }

  createShipment(orderId: number, carrier: string, trackingNumber: string): Observable<Shipment> {
    return this.http.post<Shipment>(`${this.apiUrl}/order/${orderId}`, null, {
      params: new HttpParams()
        .set('carrier', carrier)
        .set('trackingNumber', trackingNumber)
    });
  }

  getShipmentByOrderId(orderId: number): Observable<Shipment> {
    return this.http.get<Shipment>(`${this.apiUrl}/order/${orderId}`);
  }

  updateShipmentStatus(id: number, status: string): Observable<Shipment> {
    return this.http.put<Shipment>(`${this.apiUrl}/${id}/status`, null, {
      params: new HttpParams().set('status', status)
    });
  }
}
