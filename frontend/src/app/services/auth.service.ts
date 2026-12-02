import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { tap } from 'rxjs/operators';
import { Router } from '@angular/router';

export interface AuthResponse {
  token: string;
  username: string;
  role: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = `${environment.apiUrl}/auth`;
  
  // Use Angular 16+ signals for reactive state
  public currentUser = signal<AuthResponse | null>(this.getUserFromStorage());

  constructor(private http: HttpClient, private router: Router) { }

  login(credentials: any) {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credentials).pipe(
      tap(res => this.setSession(res))
    );
  }

  register(user: any) {
    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, user).pipe(
      tap(res => this.setSession(res))
    );
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  /** Signed in means a token AND the matching user record; one without the other is a broken session. */
  isAuthenticated(): boolean {
    return !!this.getToken() && !!this.currentUser();
  }

  hasRole(role: string): boolean {
    const user = this.currentUser();
    return user ? user.role === role : false;
  }

  /** Only ADMIN can create/edit products, categories and warehouses. */
  isAdmin(): boolean {
    return this.hasRole('ADMIN');
  }

  /** ADMIN and STAFF can manage inventory and customers. */
  isStaff(): boolean {
    return this.hasRole('ADMIN') || this.hasRole('STAFF');
  }

  isCustomer(): boolean {
    return this.hasRole('CUSTOMER');
  }

  /** Where a user lands after login or when they hit a page their role can't see. */
  homeRoute(): string {
    return this.isCustomer() ? '/orders' : '/dashboard';
  }

  private setSession(authResult: AuthResponse) {
    localStorage.setItem('token', authResult.token);
    localStorage.setItem('user', JSON.stringify(authResult));
    this.currentUser.set(authResult);
  }

  private getUserFromStorage(): AuthResponse | null {
    const userStr = localStorage.getItem('user');
    if (!userStr) return null;
    try {
      const user = JSON.parse(userStr) as AuthResponse;
      return user && typeof user.role === 'string' ? user : null;
    } catch {
      // Corrupt storage must not take the whole app down at startup.
      localStorage.removeItem('user');
      localStorage.removeItem('token');
      return null;
    }
  }
}
