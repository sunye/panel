import { Component } from '@angular/core';
import { CommonModule, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { UserServiceService } from '../services/user-service.service';
import { switchMap, toArray } from 'rxjs/operators';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { HttpClient, HttpEventType, HttpRequest } from '@angular/common/http';
import { GitlabApiService } from '../services/gitlab-api.service';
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
  newTeachingUnit = {
    code: '',
    name: ''
  };
  createSuccessMessage = '';
  createErrorMessage = '';

  constructor(
    public router: Router,
    public userService: UserServiceService,
    public teachingUnitService: TeachingUnitService,
    private http: HttpClient,
    private apiService: GitlabApiService,
    public appComponent: AppComponent,
    private loginService: LoginServiceService
  ) {}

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

  toggleCreateForm(): void {
    this.showCreateForm = !this.showCreateForm;
    if (!this.showCreateForm) {
      this.resetCreateForm();
    }
  }

  resetCreateForm(): void {
    this.newTeachingUnit = {
      code: '',
      name: ''
    };
    this.createSuccessMessage = '';
    this.createErrorMessage = '';
  }

  createTeachingUnit(): void {
    if (!this.newTeachingUnit.code || !this.newTeachingUnit.name) {
      this.createErrorMessage = 'Veuillez remplir tous les champs';
      return;
    }

    this.teachingUnitService.createTeachingUnit(this.newTeachingUnit).subscribe(
      (response) => {
        console.log('Teaching unit created:', response);
        this.createSuccessMessage = `UE "${this.newTeachingUnit.name}" créée avec succès !`;
        this.createErrorMessage = '';
        
        // Add the new teaching unit to the list
        this.teachingUnits.push({
          code: this.newTeachingUnit.code,
          name: this.newTeachingUnit.name
        });
        this.filteredTeachingUnits = [...this.teachingUnits];
        this.updatePaginationData();

        // Reset form after 2 seconds
        setTimeout(() => {
          this.resetCreateForm();
          this.showCreateForm = false;
        }, 2000);
      },
      (error) => {
        console.error('Error creating teaching unit:', error);
        if (error.status === 409) {
          this.createErrorMessage = 'Une UE avec ce code existe déjà';
        } else if (error.status === 400) {
          this.createErrorMessage = 'Données invalides';
        } else {
          this.createErrorMessage = `Erreur lors de la création: ${error.message}`;
        }
        this.createSuccessMessage = '';
      }
    );
  }
}
