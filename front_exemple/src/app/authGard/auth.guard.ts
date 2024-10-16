import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { LoginServiceService } from '../services/login-service.service';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  const userService = inject(LoginServiceService);

  if (!userService.isAuth()) {
    router.navigate(['/login']);
    return false;
  }

  return true;
};
