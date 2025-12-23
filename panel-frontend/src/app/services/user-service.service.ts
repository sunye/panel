import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { User } from '../User';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class UserServiceService {
  baseUrl = 'http://localhost:8082/api';

  constructor(private _http: HttpClient) { }

  addUserToTeachingUnit(username: string, teachingUnit: string): Observable<HttpResponse<any>> {
    return this._http.post<any>(this.baseUrl+"/users/"+username+"/teachingUnits/"+teachingUnit, null, { observe: 'response' });
  }

  getAllTeachingUnits(username: string): Observable<any> {
    return this._http.get<any>(this.baseUrl+"/users/"+username+"/teachingUnits");
  }

  createStudentsWithTeachingUnit(users: any[], code: string): Observable<HttpResponse<any>> {
    return this._http.post<any>(this.baseUrl+"/users/registersStudentsWithTeachingUnit?code="+code,users, { observe: 'response' })
  }

  removeUserFromTeachingUnit(username: string, teachingUnit: string): Observable<HttpResponse<any>> {
    return this._http.post<any>(this.baseUrl+"/users/"+username+"/suppTeachingUnits/"+teachingUnit, null, { observe: 'response' });
  }

}
