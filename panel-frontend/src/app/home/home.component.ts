import { Component } from '@angular/core';
import { CommonModule, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { UserServiceService } from '../services/user-service.service';
import { switchMap, toArray } from 'rxjs/operators';
import { TeachingUnitService } from '../services/teaching-unit.service';
import {
  HttpClient,
  HttpEventType,
  HttpRequest,
  HttpResponse,
} from '@angular/common/http';
import { GitlabApiService } from '../services/gitlab-api.service';
import { forkJoin } from 'rxjs';
import { AppComponent } from '../app.component';
import { User } from '../User';
import { LoginServiceService } from '../services/login-service.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [NgFor, NgIf, FormsModule, CommonModule],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css',
})
export class HomeComponent {
  teachingUnits: any[] = [];
  userTeachingUnits: any[] = [];
  filteredTeachingUnits = [...this.teachingUnits];
  filterQuery = '';
  filterType: 'name' | 'code' = 'name'; // By default, filter by name

  currentPage: number = 1;
  itemsPerPage: number = 5; // Number of items per page
  totalItems: number = 0; // Total number of items
  totalPages: number = 0; // Total number of pages
  displayedTeachingUnits: any[] = [];

  isButtonCreateTeachingUnitActive: boolean = false;
  code: string = '';
  name: string | undefined;
  students: any[] = [];
  selectedFile: any;
  uploading = false;
  successUploadMessage = '';

  successMessage: string | null = null;
  errorMessage = '';
  parseErrorMessage = '';
  successRegistrationMessage = '';
  errorRegistrationMessage = '';
  tokenMessage = '';

  user: User = new User();

  constructor(
    public router: Router,
    public userService: UserServiceService,
    public teachingUnitService: TeachingUnitService,
    private http: HttpClient,
    private apiService: GitlabApiService,
    public appComponent: AppComponent,
    private loginService: LoginServiceService
  ) {}

  ngOnInit() {
    if (this.isStudent()) {
      this.router.navigate(['/app-teaching-units-management']);
    }
    this.getAllTeachingUnits();
    this.totalItems = this.filteredTeachingUnits.length;
    this.totalPages = Math.ceil(this.totalItems / this.itemsPerPage);
    this.updatePaginationData();
    this.checkTokenValidity();
  }

  toggleActive(): void {
    this.isButtonCreateTeachingUnitActive =
      !this.isButtonCreateTeachingUnitActive;
    this.successMessage = null;
    this.successRegistrationMessage = '';
    this.errorRegistrationMessage = '';
  }

  goToProject(code: string | undefined): void {
    this.router.navigate(['/teaching-unit'], { queryParams: { id: code } });
  }

  getAllTeachingUnits() {
    const username = localStorage.getItem('username');

    // Retrieve the user's teaching units to avoid displaying them (we want to display only the teaching units in which he is not registered)
    this.userService
      .getAllTeachingUnits(username!)
      .pipe(
        switchMap((teachingUnit: any[]) => {
          return teachingUnit;
        }),
        toArray()
      )
      .subscribe((teachingUnit: any[]) => {
        for (let i = 0; i < teachingUnit.length; i++) {
          const code = teachingUnit[i]['code'];
          const name = teachingUnit[i]['name'];
          this.userTeachingUnits.push({ code: code, name: name });
        }
        const teachingUnitSet = new Set(
          this.userTeachingUnits.map((item) => `${item.code}-${item.name}`)
        );
        // All teaching units
        this.teachingUnitService
          .getAllTeachingUnits()
          .pipe(
            switchMap((teachingUnit: any[]) => {
              return teachingUnit;
            }),
            toArray()
          )
          .subscribe((teachingUnit: any[]) => {
            for (let i = 0; i < teachingUnit.length; i++) {
              const code = teachingUnit[i]['code'];
              const name = teachingUnit[i]['name'];
              const key = `${code}-${name}`; // Create a unique key for each teaching unit for verification purposes
              console.log(teachingUnitSet);
              console.log(key);
              if (!teachingUnitSet.has(key)) {
                console.log(true);
                this.teachingUnits.push({ code: code, name: name });
                //teachingUnitSet.add(key);
              }
            }
            this.filteredTeachingUnits = [...this.teachingUnits];
            this.updatePaginationData();
            console.log(this.filteredTeachingUnits);
            console.log(this.displayedTeachingUnits);
          });
      });
  }

  // Filter teaching units list
  filterTeachingUnits() {
    this.filteredTeachingUnits = this.teachingUnits.filter((teachingUnit) => {
      if (this.filterType === 'name') {
        return teachingUnit.name
          .toLowerCase()
          .includes(this.filterQuery.toLowerCase());
      } else if (this.filterType === 'code') {
        return teachingUnit.code
          .toLowerCase()
          .includes(this.filterQuery.toLowerCase());
      }
      return false;
    });

    this.updatePaginationData();
  }

  updatePaginationData() {
    this.totalItems = this.filteredTeachingUnits.length;
    this.totalPages = Math.ceil(this.totalItems / this.itemsPerPage);
    this.updatePagedTeachingUnits();
  }

  updatePagedTeachingUnits() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    const endIndex = startIndex + this.itemsPerPage;
    this.displayedTeachingUnits = this.filteredTeachingUnits.slice(
      startIndex,
      endIndex
    );
  }

  changePage(page: number) {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
      this.updatePagedTeachingUnits();
    }
  }

  onFileChange(event: any) {
    this.selectedFile = event.target.files[0];
    this.uploading = false;
    this.students.splice(0, this.students.length);
    this.parseErrorMessage = '';
    this.successUploadMessage = '';
  }

  onUpload() {
    if (this.selectedFile) {
      this.uploading = true;
      this.parseErrorMessage = '';

      const reader = new FileReader();
      reader.onload = (e) => {
        const csv = reader.result as string;
        this.parseCSV(csv);
      };
      reader.readAsText(this.selectedFile);
    }
  }

  // Check that the header contains the expected fields
  checkHeader(header: string[]): boolean {
    const correctNumberOfFields = header.length == 3;
    const expectedFields = ['Identifiant', 'Nom', 'Prénom'];
    const containsAll = header.every((value) => expectedFields.includes(value));

    return correctNumberOfFields && containsAll;
  }

  parseCSV(csv: string): void {
    // Nettoyage du contenu CSV
    csv = csv.trim().replace(/\r/g, '');

    // Détection automatique du séparateur
    const separator = csv.includes(';') ? ';' : ',';

    // Découpage des lignes
    const lines = csv.split('\n').filter(line => line.trim() !== '');

    // Suppression du BOM et nettoyage des en-têtes
    const header = lines[0].replace('\uFEFF', '').split(separator).map(h => h.trim());

    // Vérification de l’en-tête
    if (!this.checkHeader(header)) {
      this.parseErrorMessage = `En-tête invalide : L'en-tête du fichier doit contenir (uniquement) 'Identifiant', 'Nom', et 'Prénom'. Veuillez choisir un fichier avec un en-tête valide.`;
      this.uploading = false;
      return;
    }

    // Lecture des données
    this.students = lines.slice(1).map(line => {
      const values = line.split(separator).map(v => v.trim());
      const obj: any = {};
      header.forEach((key, i) => (obj[key] = values[i] || ''));
      return obj;
    });

    // Vérification de la lecture
    console.log('Étudiants lus depuis CSV:', this.students);

    this.uploading = false;
    this.successUploadMessage = 'Fichier téléversé avec succès';
    this.parseErrorMessage = '';
  }


  onSubmit() {
    let addTeacherSuccesfully = false;
    let registerStudentSuccessfully = false;
    console.log(this.students);
    console.log('Code: ' + this.code);
    console.log('UE: ' + this.name);

    // Create a JSON object for each student to send it to the backend
    this.students = this.students.map((student) => ({
      username: student['Identifiant'],
      firstname: student['Prénom'],
      lastname: student['Nom'],
      number: student['Identifiant'],
    }));
    console.log(this.students);

    const teachingUnitCredentials = { code: this.code, name: this.name };

    // Firstly we create the teaching unit
    this.teachingUnitService
      .createTeachingUnit(teachingUnitCredentials)
      .pipe(
        switchMap((response: HttpResponse<any>) => {
          if (response.status !== 200) {
            throw new Error("La création de l'unité d'enseignement a échoué.");
          }

          const teacherUsername = localStorage.getItem('username');
          if (!teacherUsername) {
            throw new Error("Nom d'utilisateur introuvable dans localStorage.");
          }

          // Secondly we add the teacher and register the students to the teaching unit
          const addTeacherCall = this.userService.addUserToTeachingUnit(
            teacherUsername,
            this.code
          );
          const registerStudentsCall =
            this.userService.createStudentsWithTeachingUnit(
              this.students,
              this.code
            );

          return forkJoin([addTeacherCall, registerStudentsCall]);
        })
      )
      .subscribe({
        next: (result: [HttpResponse<any>, HttpResponse<any>]) => {
          const teacherResponse = result[0];
          const studentsResponse = result[1];

          // HTTP status check
          addTeacherSuccesfully = teacherResponse.status === 200;
          registerStudentSuccessfully = studentsResponse.status === 200;

          if (addTeacherSuccesfully && registerStudentSuccessfully) {
            console.log('UE créée avec succès', result);
            this.resetForm();
            this.successMessage =
              "Création de l'unité d'enseignement terminée avec succès";
            this.router.navigate(['//app-teaching-units-management']);
          }
        },
        error: (error: Error) => {
          console.error("Une erreur s'est produite :", error.message);
          this.errorMessage =
            'Il existe déjà une UE ayant ce code, veuillez en choisir un autre.';
        },
      });
  }

  registerUserToTeachingUnit(code: string) {
    const username = localStorage.getItem('username');
    this.userService.addUserToTeachingUnit(username!, code).subscribe(
      (data) => {
        console.log(data);
        this.successRegistrationMessage = `Inscription à l'UE ${code} réalisée avec succès`;
        this.teachingUnits = [];
        this.userTeachingUnits = [];
        this.getAllTeachingUnits();
      },
      (error) => {
        if (error.status === 404) {
          const errorDetails = error.error.details;

          switch (errorDetails) {
            case 'User':
              this.errorRegistrationMessage = `Erreur : Nom d'utilisateur (${localStorage.getItem(
                'username'
              )}) incorrect`;
              break;
            case 'TeachingUnit':
              this.errorRegistrationMessage = `Erreur : Code (${code}) de l'UE incorrect`;
              break;
            default:
              this.errorRegistrationMessage = `Erreur : Détails de l\'erreur indisponibles`;
              break;
          }
        } else {
          this.errorRegistrationMessage = `Erreur inattendue : ${error.message}`;
        }
      }
    );
  }

  resetForm() {
    this.isButtonCreateTeachingUnitActive = false;
    this.code = '';
    this.name = '';
    this.students = [];
    this.selectedFile = null;
    this.uploading = false;
    this.teachingUnits = [];
    this.getAllTeachingUnits();
  }

  checkTokenValidity() {
    if (
      localStorage.getItem('roles')?.includes('TEACHER') ||
      localStorage.getItem('roles')?.includes('ADMIN')
    ) {
      this.apiService
        .getUserData(localStorage.getItem('gitlabToken')!)
        .subscribe(
          (data) => {
            console.log(data);
            this.tokenMessage = '';
          },
          (error) => {
            if (error.status === 401) {
              console.log('Le token est invalide ou expiré');
              this.tokenMessage =
                'Attention, le token gitlab est expiré ou invalide, veuillez le changer.';
            } else {
              console.log('Erreur lors du check du token' + error.status);
              this.tokenMessage =
                'Erreur lors de la vérification token' + error.status;
            }
          }
        );
    }
  }

  isStudent(): boolean {
    return (
      this.loginService.hasRole('STUDENT') &&
      (!this.loginService.hasRole('TEACHER') ||
        !this.loginService.hasRole('ADMIN'))
    );
  }

  hasRole(role: string): boolean {
    return this.loginService.hasRole(role);
  }
}
