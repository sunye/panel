import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
// import { LabEvaluation } from '../LabEvalution';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LabEvaluationService {
  baseUrl = 'http://localhost:8082/api/labEvaluations/';

  constructor(private _http: HttpClient) { }

  setGitLabProjectReference(labId: string, gitProject: any) {
    return this._http.post(this.baseUrl+labId+"/gitProject", gitProject);
  }

  getGitLabProjectReference(labId: string) {
    return this._http.get<any>(this.baseUrl+labId+"/gitProject");
  }
  
  getData(labId: string) {
    return this._http.get<any>(this.baseUrl+labId);
  }

  changeName(labId: string, newName: string): Observable<any> {
    let params = new HttpParams();
    params = params.append('newName', newName);
    return this._http.put(this.baseUrl+labId, null, { params: params });
  }

  changeStartDate(labId: string, newStartDate: any): Observable<any> {
    let params = new HttpParams();
    params = params.append('newStartDate', newStartDate);
    return this._http.put(this.baseUrl+labId+"/startDate", null, { params: params });
  }

  changeEndDate(labId: string, newEndDate: any): Observable<any> {
    let params = new HttpParams();
    params = params.append('newEndDate', newEndDate);
    return this._http.put(this.baseUrl+labId+"/endDate", null, { params: params });
  }

  changeGitReferenceProject(labId: string, gitProject: any): Observable<any> {
    return this._http.put(this.baseUrl+labId+"/gitProject", gitProject);
  }

  /**
   * Crée une nouvelle évaluation de laboratoire avec les groupes d'étudiants et les projets GitLab
   * Implémente le use case UC1
   */
  createEvaluationWithGroups(request: any): Observable<any> {
    return this._http.post(this.baseUrl+"with-groups", request);
  }
}
