import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { User } from '../User';

@Injectable({
  providedIn: 'root'
})
export class LoginServiceService {

  baseUrl = 'http://localhost:8082/api/users';

  constructor(private _http: HttpClient) { }

  requestHeaders = new HttpHeaders(
    {"No-Auth":"True"}
  );

  login(user: User) {
    return this._http.post(this.baseUrl+'/login', user, {headers: this.requestHeaders});
  }

  isAuth() {
    return !!localStorage.getItem('username');
  }

  logout() {
    let colorMode = localStorage.getItem('colorMode');
    localStorage.removeItem('username');
    localStorage.removeItem('roles');
    localStorage.removeItem('jwtToken');
    localStorage.clear();
    localStorage.setItem('colorMode', colorMode!)
  }

  register(user: User) {
    return this._http.post(this.baseUrl+'/registersTeacher', user);
  }

  resetUserPassword(user: User){
    return this._http.put(this.baseUrl+"/newPassword", user);
  }

  updateToken(user: User){
    return this._http.put(this.baseUrl+"/updateToken", user);
  }

  getUser(username: string){
    return this._http.get(this.baseUrl+'/'+username );
  }

  getRoles(): []{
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
