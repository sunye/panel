import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class LoginServiceService {

  constructor(private _http: HttpClient) { }

  login(user: any) {
    return this._http.post('http://localhost:3000/login', user);
  }

  isAuth() {
    return !!localStorage.getItem('username');
  }

  logout() {
    localStorage.removeItem('username');
  }

  register(user: any) {
    return this._http.post('http://localhost:3000/register', user);
  }

}
