import { Component } from '@angular/core';
import { HttpClient, HttpEventType, HttpRequest } from '@angular/common/http'; // Importation de HttpClient et des types d'événements
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-project',
  standalone: true,
  imports: [NgIf],
  templateUrl: './project.component.html',
  styleUrl: './project.component.css'
})
export class ProjectComponent {
  selectedFile: any;
  uploadProgress = 0;
  uploading = false;

  constructor(private http: HttpClient) {}

  onFilechange(event: any) {
    console.log(event.target.files[0])
    this.selectedFile = event.target.files[0]
    this.uploadProgress = 0;
    this.uploading = false; 
  }

  onUpload() {
      if (this.selectedFile) {
          this.uploading = true

          const formData = new FormData();

          formData.append("uploads", this.selectedFile);

          const req = new HttpRequest('POST', 'http://localhost:3000/uploads', formData, {
            reportProgress: true
          });

          this.http.request(req).subscribe({
            next: (event) => {
              if (event.type === HttpEventType.UploadProgress) {
                if (event.total) {
                  this.uploadProgress = Math.round((event.loaded / event.total) * 100); // Calculate percentage growth
                }
              } else if (event.type === HttpEventType.Response) {
                console.log('Fichier téléchargé avec succès:', event.body);
                setTimeout(() => {
                  this.uploading = false;
                  this.uploadProgress = 0;
                }, 2000); 
              }
            },
            error: (error) => {
              console.error('Erreur lors de l\'upload:', error);
              this.uploading = false;
            }
          });
      }
  }
}
