import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-user-login',
  standalone: true,
  imports: [ FormsModule, RouterLink],
  templateUrl: './user-login.component.html',
  styleUrl: './user-login.component.css'
})
export class UserLoginComponent {

  constructor(public router: Router) { }

  user: any = {
    username: '',
    password: ''
  };

  msg: string = '';

  onSubmit() {
    console.log('User:', this.user);
    if (this.user.username === 'admin' && this.user.password === 'admin') {
      localStorage.setItem('username', this.user.username);
      this.router.navigate(['/home']);
    } else {
      this.msg = 'Login failed';
    }
  }

}
