import { Component } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { UserServiceService } from '../services/user-service.service';
import { switchMap, toArray } from 'rxjs/operators';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { HttpClient, HttpEventType, HttpRequest, HttpResponse } from '@angular/common/http';
import { GitlabApiService } from '../services/gitlab-api.service';
import { forkJoin } from 'rxjs';


@Component({
  selector: 'app-home',
  standalone: true,
  imports: [NgFor, NgIf, FormsModule],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css'
})
export class HomeComponent {
  
  teachingUnits: any[] = [];
  userTeachingUnits: any[] = [];
  isButtonCreateTeachingUnitActive: boolean = false;
  code: string = "";
  name: string | undefined;
  students: any[] = [];
  selectedFile: any;
  uploading = false;
  uploadProgress = 0;
  successMessage: string | null = null;
  errorMessage = ''


  constructor(
    public router: Router, public userService: UserServiceService, 
    public teachingUnitService : TeachingUnitService,
    private http: HttpClient,
    private apiService: GitlabApiService)
    { }

  toggleActive(): void {
    this.isButtonCreateTeachingUnitActive = !this.isButtonCreateTeachingUnitActive; // Change la valeur du booléen
    this.successMessage = null;
  }

  goToProject(code: string | undefined): void {
    this.router.navigate(['/teaching-unit'], {queryParams: {id: code}});
  }

  ngOnInit() {
    this.getAllTeachingUnits();
  }

  getAllTeachingUnits(){
    const username = localStorage.getItem('username');

    // Récuperer les teaching units du user pour ne pas les afficher dans la liste global
    this.userService.getAllTeachingUnit(username!)
      .pipe(
        switchMap((teachingUnit: any[]) => {
          return teachingUnit;
        }),
        toArray()
      ).subscribe(
        (teachingUnit: any[]) => {
          for (let i=0; i < teachingUnit.length; i++) {
            const code = teachingUnit[i]['code'];
            const name = teachingUnit[i]['name'];
            this.userTeachingUnits.push({code: code, name: name});
          }
          const teachingUnitSet = new Set(this.userTeachingUnits.map(item => `${item.code}-${item.name}`));
          // Récupérer les teaching units
          this.teachingUnitService.getAllTeachingUnits()
          .pipe(
            switchMap((teachingUnit: any[]) => {
              return teachingUnit;
            }),
            toArray()
          ).subscribe(
            (teachingUnit: any[]) => {
              for (let i = 0; i < teachingUnit.length; i++) {
                const code = teachingUnit[i]['code'];
                const name = teachingUnit[i]['name'];
                const key = `${code}-${name}`; // Créer une clé unique pour chaque unité d'enseignement pour la vérification
                console.log(teachingUnitSet)
                console.log(key)
                if (!teachingUnitSet.has(key)) {
                  console.log(true);
                  this.teachingUnits.push({ code: code, name: name });
                  teachingUnitSet.add(key); // Ajouter la clé au Set
                }
              }
            }
          )
        }
      )
  }

  onFileChange(event: any) {
    this.selectedFile = event.target.files[0];
    this.uploadProgress = 0;
    this.uploading = false;
    this.students.splice(0, this.students.length);
  }

  onUpload() {
    if (this.selectedFile) {
      this.uploading = true;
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
    let addTeacherSuccesfully = false;
    let registerStudentSuccessfully = false;
    console.log(this.students);
    console.log("Code: " + this.code);
    console.log("UE: " + this.name);
  
    // Préparation des étudiants
    this.students = this.students.map(student => ({
      username: student.Prénom + " " + student.Nom,
      number: student.Identifiant
    }));
    console.log(this.students);
  
    const teachingUnitCredentials = { code: this.code, name: this.name };
  
    this.teachingUnitService.createTeachingUnit(teachingUnitCredentials).pipe(
      switchMap((response: HttpResponse<any>)=> {
        if (response.status !== 200) {
          throw new Error('La création de l\'unité d\'enseignement a échoué.');
        }
  
        const teacherUsername = localStorage.getItem('username');
        if (!teacherUsername) {
          throw new Error('Nom d\'utilisateur introuvable dans localStorage.');
        }
  
        const addTeacherCall = this.userService.addUserToTeachingUnit(teacherUsername, this.code);
        const registerStudentsCall = this.userService.createStudentsWithTeachingUnit(this.students, this.code);
  
        return forkJoin([addTeacherCall, registerStudentsCall]);
      })
    ).subscribe({
      next: (result: [HttpResponse<any>, HttpResponse<any>]) => {
        const teacherResponse = result[0];
        const studentsResponse = result[1];
  
        // Vérification des statuts HTTP
        addTeacherSuccesfully = teacherResponse.status === 200;
        registerStudentSuccessfully = studentsResponse.status === 200;
  
        console.log("Les logs");
        console.log(addTeacherSuccesfully);
        console.log(registerStudentSuccessfully);
  
        if (addTeacherSuccesfully && registerStudentSuccessfully) {
          console.log('UE créée avec succès', result);
          this.resetForm();
          this.successMessage = 'Création de l\'unité d\'enseignement terminée avec succès';
          this.router.navigate(['//app-teaching-units-management']);
        }
      },
      error: (error: Error) => {
        console.error('Une erreur s\'est produite :', error.message);
        this.errorMessage = 'Il existe déjà une UE ayant ce code. Veuillez en choisir un autre.';
      },
    });
  }

  resetForm() {
  this.isButtonCreateTeachingUnitActive = false;
  this.code = "";
  this.name = "";
  this.students = [];
  this.selectedFile = null;
  this.uploading = false;
  this.uploadProgress = 0;
  this.teachingUnits = [];
  this.getAllTeachingUnits();
  }
}
