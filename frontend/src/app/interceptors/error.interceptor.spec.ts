import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { ErrorToastSuppressor, errorInterceptor } from './error.interceptor';
import { AuthService } from '../services/auth.service';

describe('errorInterceptor', () => {
  let http: HttpClient;
  let controller: HttpTestingController;
  let snackBar: jasmine.SpyObj<MatSnackBar>;
  let logout: jasmine.Spy;

  const fail = (url: string, status: number, body: object | null = null) => {
    let caught: Error | undefined;
    http.get(url).subscribe({ error: (e: Error) => (caught = e) });
    controller.expectOne(url).flush(body, { status, statusText: 'x' });
    return caught;
  };

  beforeEach(() => {
    snackBar = jasmine.createSpyObj<MatSnackBar>('MatSnackBar', ['open']);
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
        { provide: MatSnackBar, useValue: snackBar }
      ]
    });
    http = TestBed.inject(HttpClient);
    controller = TestBed.inject(HttpTestingController);
    logout = spyOn(TestBed.inject(AuthService), 'logout');
  });

  afterEach(() => controller.verify());

  it('shows the server message and rethrows it', () => {
    const err = fail('/api/products', 409, { message: 'A product with SKU X already exists' });
    expect(err?.message).toBe('A product with SKU X already exists');
    expect(snackBar.open).toHaveBeenCalledWith('A product with SKU X already exists', 'Close', jasmine.any(Object));
  });

  it('signs the user out when the session has expired (401 on a normal request)', () => {
    const err = fail('/api/orders', 401);
    expect(logout).toHaveBeenCalled();
    expect(err?.message).toContain('session has expired');
  });

  it('does not treat a wrong password as an expired session or raise a toast', () => {
    const err = fail('/api/auth/login', 401, { message: 'Invalid username or password' });
    expect(logout).not.toHaveBeenCalled();
    expect(snackBar.open).not.toHaveBeenCalled();
    expect(err?.message).toBe('Invalid username or password');
  });

  it('explains permission errors using the server message when there is one', () => {
    expect(fail('/api/products', 403)?.message).toBe('You do not have permission to do that.');
  });

  it('reports an unreachable server', () => {
    expect(fail('/api/orders', 0)?.message).toContain('Cannot reach the server');
  });

  it('stays quiet while a form dialog is handling the error itself', () => {
    const suppressor = TestBed.inject(ErrorToastSuppressor);
    suppressor.begin();
    const err = fail('/api/products', 409, { message: 'Duplicate' });
    suppressor.end();
    expect(err?.message).toBe('Duplicate');
    expect(snackBar.open).not.toHaveBeenCalled();
  });
});
