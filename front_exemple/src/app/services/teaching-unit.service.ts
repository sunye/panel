import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { User } from '../User';
// import { LabEvaluation } from '../LabEvalution';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class TeachingUnitService {
  baseUrl = 'http://localhost:8082/api';

  constructor(private _http: HttpClient) { }

  getAllLabEvaluations(code: string): Observable<any> {
    return this._http.get<any>(this.baseUrl+"/teachingUnits/"+code+"/labEvaluations");
  }

  getAllTeachingUnits(): Observable<any> {
    return this._http.get<any>(this.baseUrl+"/teachingUnits/");
  }

  addLabEvalution(code: string, labEvaluation: any) {
    return this._http.post(this.baseUrl+"/teachingUnits/"+code+"/labEvaluations", labEvaluation);
  }

  createTeachingUnit(teachingUnitCredentials: any):Observable<boolean> {
    return this._http.post<boolean>(this.baseUrl+"/teachingUnits/create", teachingUnitCredentials);
  }

  getTeachingUnitUsers(code: string): Observable<any> {
    return this._http.get<any>(this.baseUrl+"/teachingUnits/"+code+"/users");
  }
  
  getData(code: string) {
    return this._http.get<any>(this.baseUrl+"/teachingUnits/"+code);
  }

  changeName(code: string, newName: string): Observable<any> {
    let params = new HttpParams();
    params = params.append('newName', newName);
    return this._http.put(this.baseUrl+"/teachingUnits/"+code, null, { params: params });
  }
  
}