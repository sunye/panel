import { Component } from '@angular/core';
import { ApiService } from '../services/api.service';
import { NgIf, JsonPipe } from '@angular/common';

@Component({
  selector: 'app-ask-api',
  standalone: true,
  imports: [NgIf, JsonPipe],
  templateUrl: './ask-api.component.html',
  styleUrl: './ask-api.component.css'
})
export class AskApiComponent {
  data: any;
  loading: boolean = false;
  error: string | null = null;

  constructor(private serviceApi: ApiService) { }

  ngOnInit() {
    this.getProjects();
  }

  getProjects() {
    this.loading = true;
    this.serviceApi.getProjects().subscribe(
      (response) => {
      this.data = response;
      this.loading = false;
    },
    (error) => {
      console.log('Error ',error);
      this.error = 'Erreur lors de la récupération des données';
      this.loading = false;
    }
  );
  }

}
