import { HttpInterceptorFn, HttpRequest, HttpHandlerFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
) => {
  const authService = inject(AuthService);
  const token = authService.getToken();
  
  if (token) {
    req = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
  }
  
  // Add user ID header if available
  const userId = authService.getUserId();
  if (userId) {
    req = req.clone({
      setHeaders: {
        'X-User-Id': userId
      }
    });
  }
  
  // Add user email header if available
  const userEmail = authService.getUserEmail();
  if (userEmail) {
    req = req.clone({
      setHeaders: {
        'X-User-Email': userEmail
      }
    });
  }
  
  return next(req);
};
