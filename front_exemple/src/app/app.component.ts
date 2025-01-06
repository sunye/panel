import { Component } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { LoginServiceService } from './services/login-service.service';
import { NgIf, CommonModule } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NgIf, CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent {
  title = 'front_app';
  colorMode = '';

  constructor(
    private login_service: LoginServiceService,
    private router: Router
  ) {
    this.colorMode = this.checkThemeColor();
  }

  ngOnInit(): void {
    setInterval(
      this.islogin,
      parseInt(localStorage.getItem('expirationDate')!) * 1000
    );
  }

  logout() {
    this.login_service.logout();
    this.router.navigate(['/login']);
  }

  islogin() {
    if (this.login_service != undefined) {
      if (this.login_service.isAuth()) {
        return true;
      } else if (!!localStorage.getItem('username')) {
        console.log('beh que ce que tu fais la');
        this.logout();
        sessionStorage.setItem(
          'endSession',
          'La session a expiré, veuillez vous reconnecter.'
        );
        return false;
      } else {
        return false;
      }
    } else {
      return true;
    }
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

  public goToAdmin() {
    this.router.navigate(['/admin']);
  }

  changeColorMode() {
    if (this.colorMode == 'bright') {
      this.colorMode = 'dark';
      localStorage.setItem('colorMode', 'dark');
      document.documentElement.style.setProperty(
        '--background-color',
        '#0f0f0f'
      );
      document.documentElement.style.setProperty('--color', 'white');
      document.documentElement.style.setProperty(
        '--bs-border-color-translucent',
        'white'
      );
    } else {
      this.colorMode = 'bright';
      localStorage.setItem('colorMode', 'bright');
      document.documentElement.style.setProperty('--background-color', 'white');
      document.documentElement.style.setProperty('--color', 'black');
      document.documentElement.style.setProperty(
        '--bs-border-color-translucent',
        'rgba(0, 0, 0, 0.175)'
      );
    }
  }

  checkThemeColor(): string {
    let color;
    if (this.islogin()) {
      color = localStorage.getItem('colorMode')!;
      if (color == 'dark') {
        document.documentElement.style.setProperty(
          '--background-color',
          '#0f0f0f'
        );
        document.documentElement.style.setProperty('--color', 'white');
        document.documentElement.style.setProperty(
          '--bs-border-color-translucent',
          'white'
        );
      }
    } else {
      if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
        color = 'dark';
        document.documentElement.style.setProperty(
          '--background-color',
          '#0f0f0f'
        );
        document.documentElement.style.setProperty('--color', 'white');
        document.documentElement.style.setProperty(
          '--bs-border-color-translucent',
          'white'
        );
      } else {
        color = 'bright';
        document.documentElement.style.setProperty(
          '--background-color',
          'white'
        );
        document.documentElement.style.setProperty('--color', 'black');
        document.documentElement.style.setProperty(
          '--bs-border-color-translucent',
          'rgba(0, 0, 0, 0.175)'
        );
      }
      localStorage.setItem('colorMode', color);
    }
    return color;
  }
}
