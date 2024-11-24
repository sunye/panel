import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { User } from '../User';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class UserServiceService {
  baseUrl = 'http://localhost:8082/api';

  constructor(private _http: HttpClient) { }

  addUserToTeachingUnit(username: string, teachingUnit: string) {
    return this._http.post(this.baseUrl+"/users/"+username+"/teachingUnits/"+teachingUnit, null);
  }

  getAllTeachingUnit(username: string): Observable<any> {
    return this._http.get<any>(this.baseUrl+"/users/"+username+"/teachingUnits");
  }
}
