import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** Sends signed-out visitors to the login page, then back where they were going. */
export const authGuard: CanActivateFn = (_route, state) =>
  inject(AuthService).isLoggedIn()
    || inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
