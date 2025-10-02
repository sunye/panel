import { Component } from '@angular/core';
import { HttpClient, HttpEventType, HttpRequest } from '@angular/common/http';
import { CommonModule, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GitlabApiService } from '../services/gitlab-api.service';
import { switchMap, toArray } from 'rxjs/operators';
import { forkJoin } from 'rxjs';
import { Router } from '@angular/router';

@Component({
  selector: 'app-project',
  standalone: true,
  imports: [NgIf, NgFor, CommonModule, FormsModule],
  templateUrl: './project.component.html',
  styleUrl: './project.component.css',
})
export class ProjectComponent {
  selectedFile: any;
  uploadProgress = 0;
  uploading = false;
  students: any[] = [];
  studentsFound: any[] = [];
  studentsNotFound: any[] = [];
  studentsFoundButNotInList: any[] = [];
  loading = false;
  projectId: string | undefined;
  token: string = '';
  showStudentList: boolean = false;
  error: string | undefined;
  selectedTable = 0;

  constructor(
    private http: HttpClient,
    private apiService: GitlabApiService,
    private router: Router
  ) {}

  goToProject(projectId: string | undefined): void {
    this.router.navigate(['/project-monitoring', projectId]);
  }

  onFilechange(event: any) {
    this.selectedFile = event.target.files[0];
    this.uploadProgress = 0;
    this.uploading = false;
    this.loading = false;
    this.students.splice(0, this.students.length);
    this.studentsFound.splice(0, this.studentsFound.length);
    this.studentsNotFound.splice(0, this.studentsNotFound.length);
    this.studentsFoundButNotInList.splice(
      0,
      this.studentsFoundButNotInList.length
    );
  }

  onUpload() {
    if (this.selectedFile) {
      this.uploading = true;
      this.token = '';
      this.projectId = undefined;
      const formData = new FormData();

      formData.append('uploads', this.selectedFile);

      const req = new HttpRequest(
        'POST',
        'http://localhost:8082/uploads/track-progress',
        formData,
        {
          reportProgress: true,
        }
      );

      this.http.request(req).subscribe({
        next: (event) => {
          if (event.type === HttpEventType.UploadProgress) {
            if (event.total) {
              this.uploadProgress = Math.round(
                (event.loaded / event.total) * 100
              ); // Calculate percentage growth
            }
          } else if (event.type === HttpEventType.Response) {
            console.log('Fichier téléchargé avec succès:', event.body);
          }
        },
        error: (error) => {
          console.error("Erreur lors de l'upload:", error);
          this.uploading = false;
        },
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

    lines.forEach((line) => {
      const values = line.split(';');
      const jsonObject: any = {};

      header.forEach((key, index) => {
        jsonObject[key] = values[index]; // We associate each value with its corresponding header
      });
      // Clear Carriage return in line and push it to the list
      this.students.push(
        JSON.parse(JSON.stringify(jsonObject).replaceAll('\\r', ''))
      );
    });
    this.students.shift(); // Remove header line
  }

  onSubmit() {
    // Reinit variables
    this.studentsFound = [];
    this.studentsNotFound = [];
    this.studentsFoundButNotInList = [];
    this.error = undefined;
    this.showStudentList = false;
    this.loading = true;

    this.apiService
      .getProjectForks(this.projectId, this.token)
      .pipe(
        switchMap((forks) => {
          let membersWithUrls = [];
          for (let i = 0; i < forks.length; i++) {
            const f = forks[i];
            const fork_url = f['web_url'];
            const membersRequest = this.apiService
              .makeGetHttpRequest(f['_links']['members'], this.token)
              .pipe(
                switchMap((members: any[]) => {
                  // Pour chaque membre, on crée un couple [membre, webUrl]
                  return members.map((member) => ({
                    member, // Le membre
                    fork_url, // L'URL du projet
                  }));
                }),
                toArray() // Cast vers un tableau d'observable pour récupérer l'ensemble des membres d'un fork
              );
            membersWithUrls.push(membersRequest);
          }
          return forkJoin(membersWithUrls);
        })
      )
      .subscribe(
        (membersWithUrls: any[]) => {
          // Tableau contenant chaque fork et à l'intérieur y'a un tableau de couple pour chaque membre du fork
          for (let i = 0; i < membersWithUrls.length; i++) {
            for (let j = 0; j < membersWithUrls[i].length; j++) {
              const username = membersWithUrls[i][j]['member']['username'];
              const name = membersWithUrls[i][j]['member']['name'];
              const url = membersWithUrls[i][j]['fork_url'];

              // Check if we find student not in the list given but still in project fork
              if (this.findStudentId(username, this.students)) {
                // Ajouter les informations du membre à la liste `studentsFound`
                this.studentsFound.push({
                  username: username,
                  name: name,
                  url: url,
                });
              } else {
                // Ajouter les informations du membre à la liste `studentsFoundButNotInList`
                this.studentsFoundButNotInList.push({
                  username: username,
                  name: name,
                  url: url,
                });
              }
            }
          }

          this.students.forEach((s) => {
            if (!this.findStudentId(s['Identifiant'], this.studentsFound)) {
              const username = s['Identifiant'];
              const name = s['Prénom'] + ' ' + s['Nom'];
              this.studentsNotFound.push({ username: username, name: name });
            }
          });
          this.loading = false;
          this.showStudentList = true;
        },
        (error) => {
          console.error(
            'Erreur lors de la récupération des forks ou des membres:',
            error
          );
          this.error =
            'Erreur lors de la récupération des forks ou des membres:\n' +
            JSON.stringify(error);
        }
      );
  }

  // returns true if id is in the list of students false otherwise
  private findStudentId(id: string, students: any[]): boolean {
    let i = 0;
    let found = false;
    while (!found && i < students.length) {
      if (students[i].username != undefined) {
        found = students[i].username == id;
      } else {
        found = students[i]['Identifiant'] == id;
      }
      i += 1;
    }
    return found;
  }
}
