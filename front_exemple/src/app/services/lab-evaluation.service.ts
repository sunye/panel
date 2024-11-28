import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
// import { LabEvaluation } from '../LabEvalution';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LabEvaluationService {
  baseUrl = 'http://localhost:8082/api/labEvaluations/';

  constructor(private _http: HttpClient) { }

  setGitLabProjectReference(labId: string, gitlabProject: any) {
    return this._http.post(this.baseUrl+labId+"/gitProject", gitlabProject);
  }

  getGitLabProjectReference(labId: string) {
    return this._http.get<any>(this.baseUrl+labId+"/gitProject");
  }
}
