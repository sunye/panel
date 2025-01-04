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

@Component({
  selector: 'app-teaching-units-management',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, FormsModule],
  templateUrl: './teaching-units-management.component.html',
  styleUrl: './teaching-units-management.component.css'
})
export class TeachingUnitsManagementComponent {
  teachingUnits: any[] = [];
  filteredTeachingUnits = [...this.teachingUnits];
  filterQuery = '';
  filterType: 'name' | 'code' = 'name'; // By default, filter by name

  currentPage: number = 1; 
  itemsPerPage: number = 5; // Number of items per page
  totalItems: number = 0;   // Total number of items
  totalPages: number = 0;   // Total number of pages
  displayedTeachingUnits:any[] = []

  constructor(
    public router: Router, 
    public userService: UserServiceService, 
    public teachingUnitService : TeachingUnitService,
    private http: HttpClient,
    private apiService: GitlabApiService,
    public appComponent: AppComponent)
    { }

    goToProject(code: string | undefined): void {
      this.router.navigate(['/teaching-unit'], {queryParams: {id: code}});
    }
  
    ngOnInit() {
      console.log(localStorage.getItem('username'));
      const username = localStorage.getItem('username');
        if (!username) {
          throw new Error('Nom d\'utilisateur introuvable dans localStorage.');
        }
      this.userService.getAllTeachingUnits(username)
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
            this.teachingUnits.push({code: code, name: name});
          }
          this.filteredTeachingUnits = [...this.teachingUnits];
          this.updatePaginationData();
        }
      )
      this.totalItems = this.filteredTeachingUnits.length;
      this.totalPages = Math.ceil(this.totalItems / this.itemsPerPage);
      this.updatePaginationData();
    }

    // Filter teaching units list 
  filterTeachingUnits() {
    this.filteredTeachingUnits = this.teachingUnits.filter(teachingUnit => {
      if (this.filterType === 'name') {
        return teachingUnit.name.toLowerCase().includes(this.filterQuery.toLowerCase());
      } else if (this.filterType === 'code') {
        return teachingUnit.code.toLowerCase().includes(this.filterQuery.toLowerCase());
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
    this.displayedTeachingUnits = this.filteredTeachingUnits.slice(startIndex, endIndex);
  }

  changePage(page: number) {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
      this.updatePagedTeachingUnits();
    }
  }
}
