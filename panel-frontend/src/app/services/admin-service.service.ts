import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { User } from '../User';

@Injectable({
  providedIn: 'root'
})
export class AdminServiceService {
  baseUrl = 'http://localhost:8082/api/users';

  constructor(private _http: HttpClient) { }

  updateUsersRoles(user: any) {
    return this._http.post(this.baseUrl+'/updateUserRole', user);
  }

}
