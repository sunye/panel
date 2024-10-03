import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { User } from '../User';

@Injectable({
  providedIn: 'root'
})
export class GitlabApiService {

  baseUrl = 'https://gitlab.univ-nantes.fr/api/v4'

  constructor(private _http: HttpClient) { }

  getUserMembershipProjects(user : User): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/users/'+user.id+'/projects?membership=true', {
      headers: {
        'PRIVATE-TOKEN' : ''+user.token
      }
    });
  }

  getUserIdByUsername(user : User): Observable<any> {
    console.log(this.baseUrl+'/users?username='+user.username)
    return this._http.get<any>(this.baseUrl+'/users?username='+user.username)
  }

}
