import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError } from 'rxjs/operators';
import { throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

/**
 * Lets a component that renders request errors itself (e.g. a form dialog showing the message
 * inline) stop the interceptor from also raising a toast for the same error.
 */
@Injectable({ providedIn: 'root' })
export class ErrorToastSuppressor {
  private depth = 0;

  get active(): boolean {
    return this.depth > 0;
  }

  begin() {
    this.depth++;
  }

  end() {
    this.depth = Math.max(0, this.depth - 1);
  }
}

function messageFor(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'Cannot reach the server. Check your connection and try again.';
  }
  const serverMessage = error.error?.message;
  if (typeof serverMessage === 'string' && serverMessage.trim()) {
    return serverMessage;
  }
  if (error.status === 403) {
    return 'You do not have permission to do that.';
  }
  if (error.status >= 500) {
    return 'Something went wrong on the server. Please try again.';
  }
  return `Request failed (${error.status}).`;
}

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const snackBar = inject(MatSnackBar);
  const authService = inject(AuthService);
  const suppressor = inject(ErrorToastSuppressor);

  // Login and register forms show their own inline errors, and a 401 there just means
  // "wrong credentials", not "session expired".
  const isAuthForm = req.url.includes('/auth/login') || req.url.includes('/auth/register');

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      let message = messageFor(error);

      if (error.status === 401 && !isAuthForm) {
        message = 'Your session has expired. Please sign in again.';
        authService.logout();
      }

      if (!isAuthForm && !suppressor.active) {
        snackBar.open(message, 'Close', { duration: 5000, panelClass: ['error-snackbar'] });
      }

      return throwError(() => new Error(message));
    })
  );
};
