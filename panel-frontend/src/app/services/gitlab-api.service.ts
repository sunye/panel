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

  getProjectMembers(projectId: string | undefined, token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/projects/'+projectId+'/members',  {
      headers: {
        'PRIVATE-TOKEN' : ''+token
      }
    })
  }

  getUserData(token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/user', {
      headers: {
        'PRIVATE-TOKEN' : ''+token
      }
    });
  }

  getProjectForks(projectId: string | undefined, token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/projects/'+projectId+'/forks',  {
      headers: {
        'PRIVATE-TOKEN' : ''+token
      }
    })
  }

  getProjectData(projectId: string | undefined, token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/projects/'+projectId,  {
      headers: {
        'PRIVATE-TOKEN' : ''+token
      }
    })
  }

  makeGetHttpRequest(request: string, token: string): Observable<any> {
    return this._http.get<any>(request, {
      headers: {
        'PRIVATE-TOKEN' : ''+token
      }
    })
  }

  getProjectPipelines(projectId: string | undefined, token: string): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/projects/'+projectId+'/pipelines',  {
      headers: {
        'PRIVATE-TOKEN' : ''+token
      }
    })
  }

  getProjectPipelineData(projectId: string | undefined, token: string, pipelineId: string | undefined): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/projects/'+projectId+'/pipelines/'+pipelineId,  {
      headers: {
        'PRIVATE-TOKEN' : ''+token
      }
    })
  }

  getProjectPipelinesJobs(projectId: string | undefined, token: string, pipelineId: string | undefined ): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/projects/'+projectId+'/pipelines/'+pipelineId+"/jobs",  {
      headers: {
        'PRIVATE-TOKEN' : ''+token
      }
    })
  }

  getProjectCommitBySha(projectId: string | undefined, token: string, commitSha: string | undefined ): Observable<any> {
    return this._http.get<any>(this.baseUrl+'/projects/'+projectId+'/repository/commits/'+commitSha,  {
      headers: {
        'PRIVATE-TOKEN' : ''+token
      }
    })
  }
}
