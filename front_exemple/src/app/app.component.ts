import { Component } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { LoginServiceService } from './services/login-service.service';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NgIf],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'front_app';

  constructor(private login_service: LoginServiceService, private router: Router) { }

  logout() {
    this.login_service.logout();
    this.router.navigate(['/login']);
  }

  islogin() {
    return this.login_service.isAuth();
  }

  public getPseudo() {
    return localStorage.getItem('username');
  }

  public login() {
    this.router.navigate(['/login']);
  }

  public hasRole(role: string) {
    return this.login_service.hasRole(role);
  }

  isActive(route: string): boolean {
    return this.router.url === route;
  }


}
