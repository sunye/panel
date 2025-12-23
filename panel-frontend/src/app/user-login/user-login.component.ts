import { Component } from '@angular/core';
import { CommonModule, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { User } from '../User';
import { LoginServiceService } from '../services/login-service.service';
import { AppComponent } from '../app.component';

@Component({
  selector: 'app-user-login',
  standalone: true,
  imports: [FormsModule, RouterLink, NgIf, CommonModule],
  templateUrl: './user-login.component.html',
  styleUrl: './user-login.component.css',
})
export class UserLoginComponent {
  constructor(
    public router: Router,
    public userService: LoginServiceService,
    public appComponent: AppComponent,
    public loginService: LoginServiceService
  ) {
    if (!!sessionStorage.getItem('endSession')) {
      this.sessionEndMsg = sessionStorage.getItem('endSession')!;
    }
  }

  user: any = {
    username: '',
    password: '',
  };

  utilisateur: User = new User();

  msg: string = '';
  sessionEndMsg: string = '';

  loading: boolean = false;

  onSubmit() {
    this.loading = true;
    this.userService.login(this.user).subscribe(
      (data: any) => {
        console.log(data);
        localStorage.setItem('username', data.username);
        localStorage.setItem('jwtToken', data.jwtToken);
        localStorage.setItem('gitlabToken', data.gitlabToken);

        localStorage.setItem('expirationDate', data.expiresIn);
        let dateInSecond = new Date();
        dateInSecond.setSeconds(
          new Date().getSeconds() +
            parseInt(localStorage.getItem('expirationDate')!)
        );
        localStorage.setItem('dateOnLogin', dateInSecond.getTime().toString());

        this.userService.setRoles(data.roles);
        console.log(this.loginService.hasRole('STUDENT'));
        if (
          this.loginService.hasRole('STUDENT') &&
          (!this.loginService.hasRole('TEACHER') ||
            !this.loginService.hasRole('ADMIN'))
        ) {
          this.router.navigate(['/app-teaching-units-management']);
        } else this.router.navigate(['/home']);
        this.loading = false;
        this.sessionEndMsg = '';
      },
      (error) => {
        switch (error.status) {
          case 401:
            this.msg = 'Erreur : Mot de passe incorrect';
            break;
          case 404:
            this.msg = "Erreur : Nom d'utilisateur incorrect";
            break;
          default:
            this.msg = `Erreur : ${error.message}`;
            break;
        }
        this.loading = false;
      }
    );
  }
}
