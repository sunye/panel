import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface GitLabConfig {
  gitlabUsername: string | null;
  hasToken: string;
}

export interface UpdateGitLabTokenRequest {
  gitlabToken: string;
  gitlabUsername: string;
}

@Injectable({
  providedIn: 'root'
})
export class UserProfileService {
  private baseUrl = 'http://localhost:8082/api/users';

  constructor(private http: HttpClient) {}

  /**
   * Get GitLab configuration for a user
   */
  getGitLabConfig(username: string): Observable<GitLabConfig> {
    return this.http.get<GitLabConfig>(`${this.baseUrl}/${username}/gitlab-config`);
  }

  /**
   * Update GitLab token for a user
   */
  updateGitLabToken(username: string, gitlabToken: string, gitlabUsername: string): Observable<any> {
    const payload: UpdateGitLabTokenRequest = {
      gitlabToken,
      gitlabUsername
    };
    
    return this.http.put(`${this.baseUrl}/${username}/gitlab-token`, payload, {
      headers: new HttpHeaders({
        'Content-Type': 'application/json'
      })
    });
  }
}
