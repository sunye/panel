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
    this.students = [];
    this.studentsFound = [];
    this.studentsNotFound = [];
    this.studentsFoundButNotInList = [];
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
        { reportProgress: true }
      );

      this.http.request(req).subscribe({
        next: (event) => {
          if (event.type === HttpEventType.UploadProgress && event.total) {
            this.uploadProgress = Math.round((event.loaded / event.total) * 100);
          } else if (event.type === HttpEventType.Response) {
            console.log('Fichier uploadé avec succès:', event.body);
          }
        },
        error: (error) => {
          console.error("Erreur d'upload:", error);
          this.uploading = false;
        },
      });

      const reader = new FileReader();
      reader.onload = () => {
        const csv = reader.result as string;
        this.parseCSV(csv);
      };
      reader.readAsText(this.selectedFile, 'utf-8');
    }
  }

  // Fonction de normalisation
  private normalize(str: string): string {
    return str
      ? str
        .toLowerCase()
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .replace(/\s+/g, '')
        .replace(/[^a-z0-9]/g, '')
      : '';
  }

  //  Lecture CSV
  parseCSV(csv: string): void {
    csv = csv.trim().replace(/\r/g, '');
    const separator = csv.includes(';') ? ';' : ',';
    const lines = csv.split('\n').filter(line => line.trim() !== '');
    const header = lines[0].replace('\uFEFF', '').split(separator).map(h => h.trim());

    this.students = lines.slice(1).map(line => {
      const values = line.split(separator).map(v => v.trim());
      const obj: any = {};
      header.forEach((key, i) => (obj[key] = values[i] || ''));
      return obj;
    });

    console.log('Étudiants lus depuis CSV:', this.students);
  }

  // Recherche(identifiant + nom/prénom)
  private findStudentId(usernameOrName: string, students: any[]): boolean {
    if (!usernameOrName) return false;
    const normValue = this.normalize(usernameOrName);

    return students.some((s) => {
      const identifiant = this.normalize(s['Identifiant']);
      const prenomNom = this.normalize(`${s['Prénom']}${s['Nom']}`);
      const nomPrenom = this.normalize(`${s['Nom']}${s['Prénom']}`);

      return (
        normValue === identifiant ||
        normValue === prenomNom ||
        normValue === nomPrenom
      );
    });
  }

  onSubmit() {
    this.studentsFound = [];
    this.studentsNotFound = [];
    this.studentsFoundButNotInList = [];
    this.error = undefined;
    this.showStudentList = false;
    this.loading = true;

    console.log('===  Lancement de la recherche ===');
    console.log('Étudiants CSV:', this.students);

    this.apiService
      .getProjectForks(this.projectId, this.token)
      .pipe(
        switchMap((forks: any[]) => {
          console.log('Forks récupérés:', forks);

          const membersWithUrls = forks.map((f: any) =>
            this.apiService
              .makeGetHttpRequest(f['_links']['members'], this.token)
              .pipe(
                switchMap((members: any[]) =>
                  members.map((member) => ({
                    member,
                    fork_url: f['web_url'],
                  }))
                ),
                toArray()
              )
          );

          return forkJoin<any[]>(membersWithUrls);
        })
      )
      .subscribe(
        (membersWithUrls: any[]) => {
          console.log('Membres GitLab:', membersWithUrls);

          for (let fork of membersWithUrls) {
            for (let m of fork) {
              const username = m.member.username;
              const name = m.member.name;
              const url = m.fork_url;

              //  Vérifie par username, name OU identifiant CSV
              if (
                this.findStudentId(username, this.students) ||
                this.findStudentId(name, this.students)
              ) {
                this.studentsFound.push({ username, name, url });
                console.log('Trouvé dans CSV:', name, username);
              } else {
                this.studentsFoundButNotInList.push({ username, name, url });
                console.log('Sur GitLab mais pas dans CSV:', name, username);
              }
            }
          }

          // Étudiants du CSV non trouvés sur GitLab (recherche complète)
          this.students.forEach((s) => {
            const fullName = `${s['Prénom']} ${s['Nom']}`;
            const identifiant = s['Identifiant'];
            const normFullName = this.normalize(fullName);
            const normIdentifiant = this.normalize(identifiant);

            const found = this.studentsFound.some(sf => {
              const normGitlabName = this.normalize(sf.name);
              const normUsername = this.normalize(sf.username);
              return (
                normGitlabName === normFullName ||
                normUsername === normFullName ||
                normUsername === normIdentifiant
              );
            });

            if (!found) {
              this.studentsNotFound.push({
                username: identifiant,
                name: fullName,
              });
              console.log('Dans CSV mais pas sur GitLab:', fullName);
            }
          });

          this.loading = false;
          this.showStudentList = true;
        },
        (error) => {
          console.error('Erreur récupération GitLab:', error);
          this.error =
            'Erreur lors de la récupération des forks ou des membres:\n' +
            JSON.stringify(error);
          this.loading = false;
        }
      );
  }
}
