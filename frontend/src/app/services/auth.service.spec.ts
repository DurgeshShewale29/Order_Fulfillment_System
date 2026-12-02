import { TestBed } from '@angular/core/testing';
import { AuthService } from './auth.service';
import { testProviders } from '../../testing/test-providers';

describe('AuthService', () => {
  const create = () => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({ providers: testProviders });
    return TestBed.inject(AuthService);
  };

  beforeEach(() => localStorage.clear());
  afterEach(() => localStorage.clear());

  it('starts signed out', () => {
    const service = create();
    expect(service.isAuthenticated()).toBeFalse();
    expect(service.currentUser()).toBeNull();
  });

  it('restores a saved session', () => {
    localStorage.setItem('token', 't');
    localStorage.setItem('user', JSON.stringify({ token: 't', username: 'sam', role: 'STAFF' }));
    const service = create();
    expect(service.isAuthenticated()).toBeTrue();
    expect(service.isStaff()).toBeTrue();
    expect(service.isAdmin()).toBeFalse();
    expect(service.homeRoute()).toBe('/dashboard');
  });

  it('survives corrupt stored data instead of crashing at startup', () => {
    localStorage.setItem('token', 't');
    localStorage.setItem('user', '{not json');
    const service = create();
    expect(service.currentUser()).toBeNull();
    expect(service.isAuthenticated()).toBeFalse();
    expect(localStorage.getItem('token')).toBeNull();
  });

  it('is not signed in with a token but no user record', () => {
    localStorage.setItem('token', 't');
    expect(create().isAuthenticated()).toBeFalse();
  });

  it('sends customers to their orders after sign-in', () => {
    localStorage.setItem('token', 't');
    localStorage.setItem('user', JSON.stringify({ token: 't', username: 'c', role: 'CUSTOMER' }));
    const service = create();
    expect(service.isCustomer()).toBeTrue();
    expect(service.homeRoute()).toBe('/orders');
  });

  it('clears everything on logout', () => {
    localStorage.setItem('token', 't');
    localStorage.setItem('user', JSON.stringify({ token: 't', username: 'a', role: 'ADMIN' }));
    const service = create();
    service.logout();
    expect(service.isAuthenticated()).toBeFalse();
    expect(localStorage.getItem('token')).toBeNull();
    expect(localStorage.getItem('user')).toBeNull();
  });
});
