import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot } from '@angular/router';
import { authGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';
import { testProviders } from '../../testing/test-providers';

describe('authGuard', () => {
  let router: Router;
  let navigate: jasmine.Spy;

  const run = (roles?: string[], url = '/orders') =>
    TestBed.runInInjectionContext(() =>
      authGuard({ data: roles ? { roles } : {} } as unknown as ActivatedRouteSnapshot, { url } as RouterStateSnapshot)
    );

  const signIn = (role: string) => {
    localStorage.setItem('token', 't');
    localStorage.setItem('user', JSON.stringify({ token: 't', username: 'u', role }));
    TestBed.inject(AuthService).currentUser.set({ token: 't', username: 'u', role });
  };

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: testProviders });
    router = TestBed.inject(Router);
    navigate = spyOn(router, 'navigate').and.resolveTo(true);
  });

  afterEach(() => localStorage.clear());

  it('sends anonymous users to login and remembers where they were going', () => {
    expect(run()).toBeFalse();
    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/orders' } });
  });

  it('lets a signed-in user through a route with no role requirement', () => {
    signIn('CUSTOMER');
    expect(run()).toBeTrue();
  });

  it('lets a role through that the route allows', () => {
    signIn('STAFF');
    expect(run(['ADMIN', 'STAFF'], '/inventory')).toBeTrue();
  });

  it('sends a customer away from a staff-only page to their own home', () => {
    signIn('CUSTOMER');
    expect(run(['ADMIN', 'STAFF'], '/inventory')).toBeFalse();
    expect(navigate).toHaveBeenCalledWith(['/orders']);
  });

  it('treats a token with no user record as signed out instead of redirect-looping', () => {
    localStorage.setItem('token', 't');
    expect(run(['ADMIN', 'STAFF'], '/dashboard')).toBeFalse();
    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/dashboard' } });
  });
});
