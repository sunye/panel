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
    let nbRole = 0;
    let roles = userService.getRoles();
    let routeRoles = route.data['roles'] as Array<string>;
    if(routeRoles){
      for(let r of roles){
        nbRole++;
        for(let role of routeRoles){
          if(r['role'] == role){
            return true;
          }
        }
      }

      //Put the student in the my UE component
      if(nbRole == 1){
        for(let r of roles){
          if(r['role'] == 'STUDENT'){
            router.navigate(['/app-teaching-units-management']);
          }else{
            // return forbidden page
            router.navigate(['/forbidden']);
            return false;
          }
        }
      }else{
        // return forbidden page
        router.navigate(['/forbidden']);
        return false;
      }
    }
    
  }else{
    router.navigate(['/login']);
    return false;
  }

  return true;
};
