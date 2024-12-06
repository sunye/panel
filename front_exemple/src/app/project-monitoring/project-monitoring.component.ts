import { Component, OnInit } from '@angular/core';
import { CommonModule, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { GitlabApiService } from '../services/gitlab-api.service';
import { switchMap, toArray } from 'rxjs/operators';
import { forkJoin } from 'rxjs';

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
  token: string | undefined;
  pipelines: any;
  pipelinesLink: string | undefined;
  status: string = "";
  // jobs: any[] = [];
  jobsFound: any[] = [];
  titleCommitLinkToLastPipeline: string | undefined;
  commitAuthor: string | undefined;
  commitLink: string | undefined;
  pipelineAndCommitAuthor: string | undefined;
  duration: string | undefined;


  constructor( private apiService: GitlabApiService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    // Récupérer le token du user
    this.token = "glpat-oqQAiB7sZtWuNt3jTc9N"

    // Récupérer le paramètre dynamique "id" de l'URL
    this.route.queryParams.subscribe(params => {
      this.projectId = params['id'];
      console.log('ID du projet:', this.projectId);
    });

    // Récupérer le nom du projet
    this.apiService.getProjectData(this.projectId, this.token).subscribe(
      data => {
        console.log(data)
        this.projectName = data.name
      },
      error => {
        console.log(error)
      }
    )

    // Récupérer les pipelines associé au projet
    this.apiService.getProjectPipelines(this.projectId, this.token)
    .pipe(
      switchMap((response) => {
        // Latest pipe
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
          }
        );
        // Get commit title and web url
        this.apiService.getProjectCommitBySha(this.projectId, this.token!, this.pipelines['sha']).subscribe(
          data => {
            console.log(data)
            this.titleCommitLinkToLastPipeline = data.title;
            this.commitLink = data.web_url;
            console.log(`Et voilà ${this.titleCommitLinkToLastPipeline}`)
            // Calcul de la durée du pipeline
          },
          error => {
            console.log(error);
          }
        );
        // Then we get the projects jobs
        return this.apiService.getProjectPipelinesJobs(this.projectId, this.token!, this.pipelines["id"]).pipe(
          switchMap((jobs: any[]) => {
            return jobs;
          })
        );
      })
    ).subscribe(
      (jobs) => {
        const status = jobs['status'];
        const name = jobs['name'];
        const stage = jobs['stage'];
        const web_url = jobs['web_url']
        console.log(status+" "+name+" "+stage+" "+web_url)
        this.jobsFound.push({status: status, name: name, stage: stage, url: web_url });
      }
    )
  }
}