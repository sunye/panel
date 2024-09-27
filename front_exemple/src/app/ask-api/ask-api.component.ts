import { Component } from '@angular/core';
import { ApiService } from '../services/api.service';
import { NgIf, JsonPipe, NgClass } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { User } from '../User';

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

  constructor(private serviceApi: ApiService) { }

  onSubmit() {
    this.loading = true;
    this.error = null

    this.serviceApi.getUserMembershipProjects(this.user).subscribe(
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

  /**
   * Change the ApiService baseURL with the button in html
   * TODO : Change second base url API and test it with a account and token for github
   */
  changeAPI(){
    this.isGitlab = !this.isGitlab
    if(this.isGitlab){
      this.buttonText = 'GitLab';
      this.serviceApi.baseUrl = 'https://gitlab.univ-nantes.fr/api/v4';
    }else{
      this.buttonText = 'GitHub';
      this.serviceApi.baseUrl = 'https://gitlab.univ-nantes.fr/api/v4';
    }
  }
}
