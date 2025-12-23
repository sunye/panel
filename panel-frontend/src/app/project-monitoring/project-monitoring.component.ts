import { Component, OnInit } from '@angular/core';
import { CommonModule, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { GitlabApiService } from '../services/gitlab-api.service';
import { switchMap, toArray } from 'rxjs/operators';
import { forkJoin } from 'rxjs';
import { AppComponent } from '../app.component';

@Component({
  selector: 'app-project-monitoring',
  standalone: true,
  imports: [NgIf, NgFor, CommonModule, FormsModule],
  templateUrl: './project-monitoring.component.html',
  styleUrl: './project-monitoring.component.css'
})
export class ProjectMonitoringComponent implements OnInit {
  projectId!: string;
  projectName!: string;
  token = localStorage.getItem('gitlabToken');
  pipelines: any;
  pipelinesLink: string | undefined;
  status: string = "";
  jobsFound: any[] = [];
  titleCommitLinkToLastPipeline: string | undefined;
  commitAuthor: string | undefined;
  commitLink: string | undefined;
  pipelineAndCommitAuthor: string | undefined;
  duration: string | undefined;
  error: string | undefined;



  constructor( private apiService: GitlabApiService, private route: ActivatedRoute, public appComponent: AppComponent) {}

  ngOnInit(): void {

    // Récupérer le paramètre dynamique "id" de l'URL
    this.route.queryParams.subscribe(params => {
      this.projectId = params['id'];
    });

    // Récupérer le nom du projet
    this.apiService.getProjectData(this.projectId, this.token!).subscribe(
      data => {
        console.log(data)
        this.projectName = data.name
      },
      error => {
        console.log(error)
        this.error = error;
      }
    )

    // Récupérer les pipelines associé au projet
    this.apiService.getProjectPipelines(this.projectId, this.token!)
    .pipe(
      switchMap((response) => {
        // Latest pipe, if there is one
        if(response.length != 0){
          this.pipelines = response[0];
          this.pipelinesLink = this.pipelines['web_url'];
          this.status = this.pipelines['status'];

          // Get Commit/Pipeline author name and compute duration
          this.apiService.getProjectPipelineData(this.projectId, this.token!, this.pipelines['id']).subscribe(
            data => {
              console.log(data)
              this.pipelineAndCommitAuthor = data.user.name
              // Calculate duration of pipeline
              const durationSeconds = Math.floor(data.duration % 60);
              const durationMinutes = Math.floor(data.duration / 60);
              const durationHours = Math.floor(durationMinutes / 60);
              this.duration = `${String(durationHours).padStart(2, '0')}:${String(durationMinutes).padStart(2, '0')}:${String(durationSeconds).padStart(2, '0')}`
            },
            error => {
              console.log(error)
              this.error = error;
            }
          );
          // Get commit title and web url
          this.apiService.getProjectCommitBySha(this.projectId, this.token!, this.pipelines['sha']).subscribe(
            data => {
              console.log(data)
              this.titleCommitLinkToLastPipeline = data.title;
              this.commitLink = data.web_url;
              // Calcul de la durée du pipeline
            },
            error => {
              console.log(error);
              this.error = error;
            }
          );
          // Then we get the projects jobs
          return this.apiService.getProjectPipelinesJobs(this.projectId, this.token!, this.pipelines["id"]).pipe(
            switchMap((jobs: any[]) => {
              return jobs;
            })
          );
        // No pipeline setup
        }else{
          this.status = "Not setup";
          this.error = "Il n'y a pas de pipeline mis en place pour ce projet";
          return [];
        }

      })
    ).subscribe(
      (jobs) => {
        if(jobs.length != 0){
          const status = jobs['status'];
          const name = jobs['name'];
          const stage = jobs['stage'];
          const web_url = jobs['web_url']
          this.jobsFound.unshift({status: status, name: name, stage: stage, url: web_url });
        }
      }
    )
  }
}