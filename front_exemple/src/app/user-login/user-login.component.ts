import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { User } from '../User';
import { LoginServiceService } from '../services/login-service.service';

@Component({
  selector: 'app-user-login',
  standalone: true,
  imports: [ FormsModule, RouterLink],
  templateUrl: './user-login.component.html',
  styleUrl: './user-login.component.css'
})
export class UserLoginComponent {

  constructor(public router: Router, public userService: LoginServiceService) { }

  user: any = {
    username: '',
    password: ''
  };

  utilisateur: User = new User();

  msg: string = '';

  onSubmit() {
    console.log('User:', this.user);
    this.userService.login(this.user).subscribe(
      (data: any) => {
        console.log(data);
        localStorage.setItem('username', this.user.username);
        localStorage.setItem('tokenAuth', data.tokenAuth);
        console.log('TokenAuth: ', data.tokenAuth);
        console.log('Roles:', data.roles);
        this.userService.setRoles(data.roles);
        this.router.navigate(['/home']);
      },
      error => {
        console.log(error);
        this.msg = 'Login failed';
      }
    );
  }

  // onRegister() {
  //   this.userService.register(this.utilisateur).subscribe(
  //     data => {
  //       console.log(data);
  //       this.msg = 'User registered';
  //       this.router.navigate(['/login']);
  //     },
  //     error => {
  //       console.log(error);
  //       this.msg = 'User not registered';
  //     }
  //   );
  // }

}
