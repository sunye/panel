import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { User } from '../User';

@Injectable({
  providedIn: 'root'
})
export class LoginServiceService {

  baseUrl = 'http://localhost:8082/userAccount';

  constructor(private _http: HttpClient) { }

  login(user: User) {
    return this._http.post(this.baseUrl+'/login', user);
  }

  isAuth() {
    return !!localStorage.getItem('username');
  }

  logout() {
    localStorage.removeItem('username');
  }

  register(user: any) {
    return this._http.post(this.baseUrl+'/register', user);
  }

}
