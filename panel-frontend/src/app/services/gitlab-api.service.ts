import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { User } from '../User';

@Injectable({
  providedIn: 'root'
})
export class GitlabApiService {

  baseUrl = 'http://localhost:8080/api/v4'

  constructor(private _http: HttpClient) { }

  getUserMembershipProjects(user: User): Observable<any> {
    return this._http.get<any>(this.baseUrl + '/users/' + user.id + '/projects?membership=true', {
      headers: {
        'PRIVATE-TOKEN': '' + user.token
      }
    });
  }

  getUserIdByUsername(user: User): Observable<any> {
    console.log(this.baseUrl + '/users?username=' + user.username)
    return this._http.get<any>(this.baseUrl + '/users?username=' + user.username)
  }

  getProjectMembers(projectId: string | undefined, token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl + '/projects/' + projectId + '/members', {
      headers: {
        'PRIVATE-TOKEN': '' + token
      }
    })
  }

  getUserData(token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl + '/user', {
      headers: {
        'PRIVATE-TOKEN': '' + token
      }
    });
  }

  getProjectForks(projectId: string | undefined, token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl + '/projects/' + projectId + '/forks', {
      headers: {
        'PRIVATE-TOKEN': '' + token
      }
    })
  }

  getProjectData(projectId: string | undefined, token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl + '/projects/' + projectId, {
      headers: {
        'PRIVATE-TOKEN': '' + token
      }
    })
  }

  makeGetHttpRequest(request: string, token: string): Observable<any> {
    return this._http.get<any>(request, {
      headers: {
        'PRIVATE-TOKEN': '' + token
      }
    })
  }

  getProjectPipelines(projectId: string | undefined, token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl + '/projects/' + projectId + '/pipelines', {
      headers: {
        'PRIVATE-TOKEN': '' + token
      }
    })
  }

  getProjectPipelineData(projectId: string | undefined, token: string, pipelineId: string | undefined): Observable<any> {
    return this._http.get<any>(this.baseUrl + '/projects/' + projectId + '/pipelines/' + pipelineId, {
      headers: {
        'PRIVATE-TOKEN': '' + token
      }
    })
  }

  getProjectPipelinesJobs(projectId: string | undefined, token: string, pipelineId: string | undefined): Observable<any> {
    return this._http.get<any>(this.baseUrl + '/projects/' + projectId + '/pipelines/' + pipelineId + "/jobs", {
      headers: {
        'PRIVATE-TOKEN': '' + token
      }
    })
  }

  getProjectCommitBySha(projectId: string | undefined, token: string, commitSha: string | undefined): Observable<any> {
    return this._http.get<any>(this.baseUrl + '/projects/' + projectId + '/repository/commits/' + commitSha, {
      headers: {
        'PRIVATE-TOKEN': '' + token
      }
    })
  }

  // Check if a GitLab user exists by username
  checkUserExists(username: string): Observable<boolean> {
    const token = localStorage.getItem('gitlabToken') || '';
    return new Observable<boolean>(observer => {
      this._http.get<any[]>(this.baseUrl + '/users?username=' + username, {
        headers: {
          'PRIVATE-TOKEN': token
        }
      }).subscribe({
        next: (users) => {
          observer.next(users && users.length > 0);
          observer.complete();
        },
        error: () => {
          observer.next(false);
          observer.complete();
        }
      });
    });
  }

  // Create a new GitLab user
  createUser(user: any): Observable<any> {
    const token = localStorage.getItem('gitlabToken') || '';
    return this._http.post<any>(this.baseUrl + '/users', user, {
      headers: {
        'PRIVATE-TOKEN': token
      }
    });
  }
}
