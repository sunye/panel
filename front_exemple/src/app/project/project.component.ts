import { Component } from '@angular/core';
import { HttpClient, HttpEventType, HttpRequest } from '@angular/common/http';
import { CommonModule, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GitlabApiService } from '../services/gitlab-api.service';
import { switchMap } from 'rxjs/operators';
import { forkJoin } from 'rxjs'


@Component({
  selector: 'app-project',
  standalone: true,
  imports: [NgIf, NgFor, CommonModule, FormsModule],
  templateUrl: './project.component.html',
  styleUrl: './project.component.css'
})
export class ProjectComponent {
  selectedFile: any;
  uploadProgress = 0;
  uploading = false;
  students: any[] = [];
  studentsFound: string[] = []
  studentsNotFound: string[] = []
  loading = false;
  projectId: string | undefined;
  token: string = "";
  showStudentList: boolean = false;

  constructor(private http: HttpClient, private apiService: GitlabApiService) {}

  onFilechange(event: any) {
    this.selectedFile = event.target.files[0];
    this.uploadProgress = 0;
    this.uploading = false;
    this.loading = false;
    this.students.splice(0, this.students.length);
    this.studentsFound.splice(0, this.studentsFound.length);
    this.studentsNotFound.splice(0, this.studentsNotFound.length);
  }

  onUpload() {
      if (this.selectedFile) {
          this.uploading = true;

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
      }
  }

  parseCSV(csv: string): void {
    const lines = csv.split('\n');
    const header = lines[0].split(';'); // We assume that the first line contains the headers

    lines.forEach(line => {
      const values = line.split(';');
      const jsonObject : any = {};

      header.forEach((key, index) => {
        jsonObject[key] = values[index]; // We associate each value with its corresponding header
      });

      this.students.push(jsonObject);
    });
  }
  
  onSubmit() {
    this.loading = true;

    this.apiService.getProjectForks(this.projectId,this.token)
    .pipe(
      switchMap((forks) => {
        let membersRequests = []
        for (let i=0; i < forks.length; i++) {
          const f = forks[i];
          membersRequests.push( this.apiService.makeGetHttpRequest(f['_links']['members'], this.token));
        }
        return forkJoin(membersRequests);
      })
    ).subscribe(
      (membersList: any[]) => {
        for (let i=0; i < membersList.length; i++) {
          const l = membersList[i];
          for (let j=0; j < l.length; j++) {
            this.studentsFound.push(l[j]['username']);
          }
        }

        let studentsIds = this.students.map(json => {return json['Id']})
        studentsIds.shift(); // Remove the header (Id)
        studentsIds.forEach(s => {
          if(!this.studentsFound.includes(s)) {
              this.studentsNotFound.push(s);
          }
        })
        this.loading = false;
        this.showStudentList = true;
      },
      (error) => {
        console.error('Erreur lors de la récupération des forks ou des membres:', error);
      }
    );
  }
}
