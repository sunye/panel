import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { User } from '../User';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class GithubApiService {

  baseUrl = 'https://api.github.com'

  constructor(private _http: HttpClient) { }

  getUserMembershipProjects(user : User): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/user/repos', {
      headers: {
        'Authorization' : 'Bearer '+user.token
      }
    });
  }
}
