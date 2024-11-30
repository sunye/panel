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

  if(userService.isAuth()){
    let roles = userService.getRoles();
    let routeRoles = route.data['roles'] as Array<string>;
    if(routeRoles){
      console.log('Roles Guard:', roles);
      for(let role of routeRoles){
        for(let r of roles){
          if(r['role'] == role){
            return true;
          }
        }
      }
      // return forbidden page
      router.navigate(['/forbidden']);
      return false;
    }

  }else{
    router.navigate(['/login']);
    return false;
  }

  return true;
};
