import { Component } from '@angular/core';
import { CommonModule, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { UserServiceService } from '../services/user-service.service';
import { switchMap, toArray } from 'rxjs/operators';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { AppComponent } from '../app.component';
import { LoginServiceService } from '../services/login-service.service';

@Component({
  selector: 'app-teaching-units-management',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, FormsModule],
  templateUrl: './teaching-units-management.component.html',
  styleUrl: './teaching-units-management.component.css',
})
export class TeachingUnitsManagementComponent {
  teachingUnits: any[] = [];
  filteredTeachingUnits = [...this.teachingUnits];
  filterQuery = '';
  filterType: 'name' | 'code' = 'name'; // By default, filter by name

  currentPage: number = 1;
  itemsPerPage: number = 5; // Number of items per page
  totalItems: number = 0; // Total number of items
  totalPages: number = 0; // Total number of pages
  displayedTeachingUnits: any[] = [];

  successUnregistrationMessage = '';
  errorUnregistrationMessage = '';

  // Create teaching unit form
  showCreateForm = false;
  newTeachingUnit = { code: '', name: '' };
  createSuccessMessage = '';
  createErrorMessage = '';

  constructor(
    public router: Router,
    public userService: UserServiceService,
    public teachingUnitService: TeachingUnitService,
    public appComponent: AppComponent,
    private loginService: LoginServiceService
  ) { }

  goToProject(code: string | undefined): void {
    this.router.navigate(['/teaching-unit'], { queryParams: { id: code } });
  }

  ngOnInit() {
    console.log(localStorage.getItem('username'));
    const username = localStorage.getItem('username');
    if (!username) {
      throw new Error("Nom d'utilisateur introuvable dans localStorage.");
    }
    this.getAllTeachingUnits(username);
    this.totalItems = this.filteredTeachingUnits.length;
    this.totalPages = Math.ceil(this.totalItems / this.itemsPerPage);
    this.updatePaginationData();
  }

  getAllTeachingUnits(username: string) {
    this.userService
      .getAllTeachingUnits(username)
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
          this.teachingUnits.push({ code: code, name: name });
        }
        this.filteredTeachingUnits = [...this.teachingUnits];
        this.updatePaginationData();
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

  unregisterUserFromTeachingUnit(code: string) {
    const username = localStorage.getItem('username');
    this.userService.removeUserFromTeachingUnit(username!, code).subscribe(
      (data) => {
        console.log(data);
        this.successUnregistrationMessage = `Désinscription de l'UE ${code} réalisée avec succès`;
        this.teachingUnits = [];
        this.getAllTeachingUnits(username!);
      },
      (error) => {
        if (error.status === 404) {
          const errorDetails = error.error.details;

          switch (errorDetails) {
            case 'User':
              this.errorUnregistrationMessage = `Erreur : Nom d'utilisateur (${localStorage.getItem(
                'username'
              )}) incorrect`;
              break;
            case 'TeachingUnit':
              this.errorUnregistrationMessage = `Erreur : Code (${code}) de l'UE incorrect`;
              break;
            default:
              this.errorUnregistrationMessage = `Erreur : Détails de l\'erreur indisponibles`;
              break;
          }
        } else {
          this.errorUnregistrationMessage = `Erreur inattendue : ${error.message}`;
        }
      }
    );
  }

  confirmUnsuscribUserToTeaching(code: string): void {
    const isConfirmed = confirm(
      'Are you sure you want to unsuscribe to this UE?'
    );
    if (isConfirmed) {
      this.unregisterUserFromTeachingUnit(code);
    }
  }

  isStudent(): boolean {
    return (
      this.loginService.hasRole('STUDENT') &&
      (!this.loginService.hasRole('TEACHER') ||
        !this.loginService.hasRole('ADMIN'))
    );
  }

  // Student list input
  studentList: string = '';

  toggleCreateForm(): void {
    this.showCreateForm = !this.showCreateForm;
    if (!this.showCreateForm) {
      // Reset form when closing
      this.newTeachingUnit = { code: '', name: '' };
      this.studentList = '';
      this.createSuccessMessage = '';
      this.createErrorMessage = '';
    }
  }

  createTeachingUnit(): void {
    this.createSuccessMessage = '';
    this.createErrorMessage = '';

    if (!this.newTeachingUnit.code || !this.newTeachingUnit.name) {
      this.createErrorMessage = 'Veuillez remplir tous les champs obligatoires';
      return;
    }

    // 1. Create Teaching Unit
    this.teachingUnitService.createTeachingUnit(this.newTeachingUnit).subscribe({
      next: (response) => {
        // 2. Add current user (teacher) to the new TU
        const username = localStorage.getItem('username');
        if (username) {
          this.userService.addUserToTeachingUnit(username, this.newTeachingUnit.code).subscribe({
            next: () => {
              // 3. Add students if provided
              if (this.studentList && this.studentList.trim()) {
                this.addStudentsToTeachingUnit(this.newTeachingUnit.code, username);
              } else {
                this.finishCreation(username);
              }
            },
            error: (err) => {
              console.error('Error adding teacher to TU:', err);
              this.createErrorMessage = 'UE créée, mais erreur lors de l\'ajout de l\'enseignant.';
            }
          });
        }
      },
      error: (error) => {
        console.error('Error creating teaching unit:', error);
        if (error.status === 409) {
          this.createErrorMessage = 'Une UE avec ce code existe déjà';
        } else {
          this.createErrorMessage = 'Erreur lors de la création de l\'UE';
        }
      }
    });
  }

  addStudentsToTeachingUnit(code: string, username: string): void {
    const students = this.studentList.split('\n')
      .map(line => line.trim())
      .filter(line => line.length > 0)
      .map(studentNumber => ({
        username: studentNumber,
        number: studentNumber,
        password: 'Password123!' // Default password if new account
      }));

    if (students.length === 0) {
      this.finishCreation(username);
      return;
    }

    this.userService.createStudentsWithTeachingUnit(students, code).subscribe({
      next: () => {
        this.finishCreation(username);
      },
      error: (err) => {
        console.error('Error adding students:', err);
        this.createErrorMessage = 'UE créée et enseignant ajouté, mais erreur lors de l\'ajout des étudiants.';
        // Still reload list to show what was done
        this.finishCreation(username);
      }
    });
  }

  finishCreation(username: string): void {
    this.createSuccessMessage = `Unité d'enseignement "${this.newTeachingUnit.name}" créée avec succès`;
    this.newTeachingUnit = { code: '', name: '' };
    this.studentList = '';

    // Reload teaching units list
    this.teachingUnits = [];
    this.getAllTeachingUnits(username);
  }
}
