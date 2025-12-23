import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { User } from '../User';

@Injectable({
  providedIn: 'root',
})
export class LoginServiceService {
  baseUrl = 'http://localhost:8082/api/users';
  date: Date | undefined = undefined;

  constructor(private _http: HttpClient) {
    if (!!localStorage.getItem('username')) {
      this.date = new Date(parseInt(localStorage.getItem('dateOnLogin')!));
    }
  }

  requestHeaders = new HttpHeaders({ 'No-Auth': 'True' });

  login(user: User) {
    this.date = new Date();
    return this._http.post(this.baseUrl + '/login', user, {
      headers: this.requestHeaders,
    });
  }

  isAuth() {
    if (this.date != undefined) {
      if (!!localStorage.getItem('expirationDate')) {
        this.date.setSeconds(
          new Date().getSeconds() +
          parseInt(localStorage.getItem('expirationDate')!)
        );
        localStorage.removeItem('expirationDate');
      }
      return !!localStorage.getItem('username') && this.date > new Date();
    }
    return !!localStorage.getItem('username');
  }

  logout() {
    let colorMode = localStorage.getItem('colorMode');
    this.date = undefined;
    localStorage.removeItem('username');
    localStorage.removeItem('roles');
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('gitlabToken');
    localStorage.clear();
    localStorage.setItem('colorMode', colorMode!);
  }

  register(user: User) {
    return this._http.post(this.baseUrl + '/registersTeacher', user);
  }

  registerStudent(user: User) {
    return this._http.post(this.baseUrl + '/registersStudent', user, {
      headers: this.requestHeaders,
    });
  }

  registerTeacher(user: User) {
    return this._http.post(this.baseUrl + '/registersTeacher', user, {
      headers: this.requestHeaders,
    });
  }

  resetUserPassword(user: User) {
    return this._http.put(this.baseUrl + '/newPassword', user);
  }

  updateToken(user: User) {
    return this._http.put(this.baseUrl + '/updateToken', user);
  }

  getUser(username: string) {
    return this._http.get(this.baseUrl + '/' + username);
  }

  getRoles(): [] {
    return JSON.parse(localStorage.getItem('roles') || '[]');
  }

  setRoles(roles: []) {
    localStorage.setItem('roles', JSON.stringify(roles));
  }

  public hasRole(role: string) {
    const userRoles = this.getRoles();
    for (let userRole of userRoles) {
      if (userRole['role'] === role) {
        return true;
      }
    }
    return false;
  }

  public getToken(): string | null {
    return localStorage.getItem('jwtToken');
  }
}
