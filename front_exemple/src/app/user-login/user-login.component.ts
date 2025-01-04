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
  imports: [ FormsModule, RouterLink, NgIf, CommonModule],
  templateUrl: './user-login.component.html',
  styleUrl: './user-login.component.css'
})
export class UserLoginComponent {

  constructor(public router: Router, public userService: LoginServiceService, public appComponent: AppComponent) { }

  user: any = {
    username: '',
    password: ''
  };

  utilisateur: User = new User();

  msg: string = '';
  loading: boolean = false;

  onSubmit() {
    this.loading = true;
    this.userService.login(this.user).subscribe(
      (data: any) => {
        console.log(data)
        localStorage.setItem('username', data.username);
        localStorage.setItem('jwtToken', data.jwtToken);
        localStorage.setItem('gitlabToken', data.gitlabToken);
        this.userService.setRoles(data.roles);
        this.router.navigate(['/home']);
        this.loading = false; 
      },
      error => {
        switch (error.status) {
          case 401:
            this.msg = 'Erreur : Mot de passe incorrect';
            break;
          case 404:
            this.msg = 'Erreur : Nom d\'utilisateur incorrect';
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
