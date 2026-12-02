import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { jwtInterceptor } from './jwt.interceptor';

describe('jwtInterceptor', () => {
  let http: HttpClient;
  let controller: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(withInterceptors([jwtInterceptor])), provideHttpClientTesting()]
    });
    http = TestBed.inject(HttpClient);
    controller = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    controller.verify();
    localStorage.clear();
  });

  it('adds the bearer token when one is stored', () => {
    localStorage.setItem('token', 'abc.def');
    http.get('/api/x').subscribe();
    expect(controller.expectOne('/api/x').request.headers.get('Authorization')).toBe('Bearer abc.def');
  });

  it('sends no Authorization header when signed out', () => {
    http.get('/api/x').subscribe();
    expect(controller.expectOne('/api/x').request.headers.has('Authorization')).toBeFalse();
  });
});
