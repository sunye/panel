import { Component } from '@angular/core';
import { GitlabApiService } from '../services/gitlab-api.service';
import { NgIf, JsonPipe, NgClass } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { User } from '../User';
import { GithubApiService } from '../services/github-api.service';

@Component({
  selector: 'app-ask-api',
  standalone: true,
  imports: [NgIf, JsonPipe, FormsModule, ReactiveFormsModule, NgClass],
  templateUrl: './ask-api.component.html',
  styleUrl: './ask-api.component.css'
})
export class AskApiComponent {
  loading: boolean = false;
  description: boolean = false;
  isGitlab: boolean = true;
  buttonText: string = 'GitLab'
  error: string | null = null;

  user: User = new User();
  projectDescription: string | undefined = "";
  data: any;
  result: any = [];

  constructor(private serviceApi: GitlabApiService, private githubApiService : GithubApiService) { }

  onSubmit() {
    this.loading = true;
    this.error = null;

    let observable = null;
    if (this.isGitlab) {
      observable = this.serviceApi.getUserMembershipProjects(this.user);
    } else {
      observable = this.githubApiService.getUserMembershipProjects(this.user);
    }
    

    observable.subscribe(
      (response) => {
      this.data = response;
      console.log(this.data.length+" data length")
      this.loading = false;
    },
    (error) => {
      console.log('Error ',error);
      this.error = 'Erreur lors de la récupération des données';
      this.loading = false;
    }
  );
  }

  /**
   * search all project with the similar input description
   * if no description is given there is still a problem 
   * because we don't obtain all the user project just the project with description="", 
   * not the project where the description = null
   */
  searchByDescription() {
    this.loading = true;
    this.result = [];
    
    for(let i=0; i< this.data.length; i++){
      if(this.data[i]["description"] != null && this.data[i]["description"].includes(this.projectDescription?.toUpperCase())){
          this.result.push(this.data[i]);
      }
    }

    this.loading = false;
    this.description = true;
    console.log(this.result.length+" resu length")
  }

  
  changeAPI(){
    this.isGitlab = !this.isGitlab
    if(this.isGitlab){
      this.buttonText = 'GitLab';
    }else{
      this.buttonText = 'GitHub';
    }
  }
}
