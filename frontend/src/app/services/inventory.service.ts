import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

export interface Inventory {
  id: number;
  product: any;
  warehouse: any;
  quantityAvailable: number;
  reservedQuantity: number;
}

@Injectable({
  providedIn: 'root'
})
export class InventoryService {
  private apiUrl = `${environment.apiUrl}/inventory`;

  constructor(private http: HttpClient) { }

  getInventory(productId?: number, warehouseId?: number): Observable<Inventory[]> {
    let params = new HttpParams();
    if (productId) params = params.set('productId', productId.toString());
    if (warehouseId) params = params.set('warehouseId', warehouseId.toString());

    return this.http.get<Inventory[]>(this.apiUrl, { params });
  }

  getLowStock(threshold: number = 10): Observable<Inventory[]> {
    return this.http.get<Inventory[]>(`${this.apiUrl}/low-stock`, {
      params: new HttpParams().set('threshold', threshold.toString())
    });
  }

  adjustInventory(id: number, delta: number, reason: string): Observable<Inventory> {
    return this.http.put<Inventory>(`${this.apiUrl}/${id}/adjust`, { delta, reason });
  }
}
