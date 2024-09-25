import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ApiService {

  constructor(private _http: HttpClient) { }

  getProjects(): Observable<any> {
    return this._http.get<any>('https://gitlab.univ-nantes.fr/api/v4/users/12373/projects?private_token=glpat-wjQ32kzDm6sy3Gzyt2Y4');
  }

}
