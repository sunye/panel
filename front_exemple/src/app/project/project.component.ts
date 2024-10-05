import { Component } from '@angular/core';
import { HttpClient, HttpEventType, HttpRequest } from '@angular/common/http';
import { CommonModule, NgFor, NgIf } from '@angular/common';

@Component({
  selector: 'app-project',
  standalone: true,
  imports: [NgIf, NgFor, CommonModule],
  templateUrl: './project.component.html',
  styleUrl: './project.component.css'
})
export class ProjectComponent {
  selectedFile: any;
  uploadProgress = 0;
  uploading = false;
  students: any[] = [];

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
              }
            },
            error: (error) => {
              console.error('Erreur lors de l\'upload:', error);
              this.uploading = false;
            }
          });

          const reader = new FileReader();
          reader.onload = (e) => {
            const csv = reader.result as string;
            this.parseCSV(csv);
          };
          reader.readAsText(this.selectedFile);
          console.log(this.students)

      }
  }

  parseCSV(csv: string): void {
    const lines = csv.split('\n');
    const header = lines[0].split(';'); // We assume that the first line contains the headers

    lines.forEach(line => {
      const values = line.split(';');
      const jsonObject : any = {}

      header.forEach((key, index) => {
        jsonObject[key] = values[index]; // We associate each value with its corresponding header
      });

      this.students.push(jsonObject)
    });
  }
}
