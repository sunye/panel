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
  token: string = "glpat-oqQAiB7sZtWuNt3jTc9N";
  pipelines: any;
  pipelinesLink: string | undefined;
  status: string = "";
  // jobs: any[] = [];
  jobsFound: any[] = [];

  constructor( private apiService: GitlabApiService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    // Récupérer le paramètre dynamique "id" de l'URL
    this.route.queryParams.subscribe(params => {
      this.projectId = params['id'];
      console.log('ID du projet:', this.projectId);
    });

    this.apiService.getProjectPipelines(this.projectId, this.token)
    .pipe(
      switchMap((response) => {
        // Latest pipe
        this.pipelines = response[0];
        this.pipelinesLink = this.pipelines['web_url'];
        this.status = this.pipelines['status'];
        // Then we get the projects jobs
        return this.apiService.getProjectPipelinesJobs(this.projectId, this.token, this.pipelines["id"]).pipe(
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