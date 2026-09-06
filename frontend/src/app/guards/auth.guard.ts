import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated()) {
    const expectedRoles = route.data?.['roles'] as Array<string>;
    if (expectedRoles) {
      const userRole = authService.currentUser()?.role;
      if (userRole && expectedRoles.includes(userRole)) {
        return true;
      } else {
        router.navigate(['/dashboard']); // or unauthorized page
        return false;
      }
    }
    return true;
  }

  router.navigate(['/login'], { queryParams: { returnUrl: state.url } });
  return false;
};
