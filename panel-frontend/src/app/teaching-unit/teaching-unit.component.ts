import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { switchMap, toArray } from 'rxjs/operators';
import { UserServiceService } from '../services/user-service.service';
import { AppComponent } from '../app.component';
import { LoginServiceService } from '../services/login-service.service';

@Component({
  selector: 'app-teaching-unit',
  standalone: true,
  imports: [NgFor, NgIf, FormsModule, CommonModule],
  templateUrl: './teaching-unit.component.html',
  styleUrl: './teaching-unit.component.css',
})
export class TeachingUnitComponent {
  labEvaluations: any[] = [];
  code: string | null | undefined;

  labEvaluation: any = {
    name: '',
    startDate: '',
    endDate: '',
  };

  selectedTable = 1;
  selectedForm = 0;
  actualTeachingUnit: any = {};
  tempFormData: any = {};
  tempUserSelected: any = null;
  hoveredUser: any = null;
  teachingUnitStudent: any[] = [];

  errorMessage: string | undefined;
  error: string | undefined;

  filteredLabEvaluations = [...this.labEvaluations];
  selectedStatus: string = ''; // Value of selected label (expired, current, up comming)
  filterQuery = '';

  currentPage: number = 1;
  itemsPerPage: number = 5; // Number of items per page
  totalItems: number = 0; // Total number of items
  totalPages: number = 0; // Total number of pages
  displayedEvaluations: any[] = [];

  constructor(
    public router: Router,
    private route: ActivatedRoute,
    public teachingUnitService: TeachingUnitService,
    public userService: UserServiceService,
    public appComponent: AppComponent,
    public loginService: LoginServiceService
  ) {}

  ngOnInit() {
    this.labEvaluations = [];
    // Retrieve teaching unit id
    this.route.queryParams.subscribe((params) => {
      this.code = params['id'];
    });
    console.log(this.code);
    this.getTeachingData(this.code);
    this.getAllLabEvaluations(this.code);

    this.totalItems = this.filteredLabEvaluations.length;
    this.totalPages = Math.ceil(this.totalItems / this.itemsPerPage);
    this.updatePagedEvaluations();
    this.getTeacherWithToken(this.code);
  }

  // Filter lab evaluation list
  filterLabEvaluations() {
    this.filteredLabEvaluations = this.labEvaluations.filter((evaluation) => {
      const matchesName = evaluation.name
        .toLowerCase()
        .includes(this.filterQuery.toLowerCase());
      const matchesStatus = this.selectedStatus
        ? this.isStatusMatching(evaluation)
        : true;
      return matchesName && matchesStatus;
    });

    // Compute total number of elements and pages after filtering
    this.totalItems = this.filteredLabEvaluations.length;
    this.totalPages = Math.ceil(this.totalItems / this.itemsPerPage);
    this.currentPage = 1;
    this.updatePagedEvaluations();
  }

  updatePagedEvaluations() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    const endIndex = startIndex + this.itemsPerPage;
    this.displayedEvaluations = this.filteredLabEvaluations.slice(
      startIndex,
      endIndex
    );
  }

  changePage(page: number) {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
      this.updatePagedEvaluations();
    }
  }

  // Filter by selected label
  filterByStatus(status: string) {
    this.selectedStatus = status;
    this.filterLabEvaluations();
  }

  // Check if the evaluation corresponds to the selected label
  isStatusMatching(evaluation: any): boolean {
    //const currentDate = new Date();
    switch (this.selectedStatus) {
      case 'expired':
        return this.isExpired(evaluation.startDate, evaluation.endDate);
      //return new Date(evaluation.endDate) < currentDate;
      case 'ongoing':
        return this.isOngoing(evaluation.startDate, evaluation.endDate);
      //return new Date(evaluation.startDate) <= currentDate && new Date(evaluation.endDate) >= currentDate;
      case 'upcoming':
        return this.isUpcoming(evaluation.startDate, evaluation.endDate);
      //return new Date(evaluation.startDate) > currentDate;
      default:
        return true;
    }
  }

  isExpired(startDate: string, endDate: string): boolean {
    const today = new Date();
    const end = new Date(endDate);

    today.setHours(0, 0, 0, 0);
    end.setHours(0, 0, 0, 0);
    return end < today;
  }

  isOngoing(startDate: string, endDate: string): boolean {
    const today = new Date();
    const start = new Date(startDate);
    const end = new Date(endDate);

    today.setHours(0, 0, 0, 0);
    start.setHours(0, 0, 0, 0);
    end.setHours(0, 0, 0, 0);
    return start <= today && end >= today;
  }

  isUpcoming(startDate: string, endDate: string): boolean {
    const today = new Date();
    const start = new Date(startDate);

    today.setHours(0, 0, 0, 0);
    start.setHours(0, 0, 0, 0);
    return start > today;
  }

  // Reset label filter
  clearStatusFilter() {
    this.selectedStatus = '';
    this.filterLabEvaluations();
  }

  goToProject(code: string | undefined): void {
    localStorage.setItem('teachingUnitCode', this.code!);

    this.router.navigate(['/lab-evaluation'], { queryParams: { id: code } });
  }

  getTeacherWithToken(code: string | undefined | null) {
    this.teachingUnitService.getTeacherWithToken(code!).subscribe(
      (data) => {
        localStorage.setItem('gitlabToken', data['token']);
      },
      (error) => {
        console.log(error);
      }
    );
  }

  getTeachingData(code: string | undefined | null) {
    this.teachingUnitService.getData(code!).subscribe(
      (data) => {
        console.log(data);
        if (data != null) {
          this.actualTeachingUnit = { code: data.code, name: data.name };
        }
      },
      (error) => {
        if (error.status === 404) {
          console.log("Le code de l'UE est incorrect");
        } else {
          console.log("Erreur lors de la récupèration de l'UE " + code);
        }

        this.error = error;
      }
    );
    this.getTeachingUnitUsers(code);
  }

  getTeachingUnitUsers(code: string | undefined | null) {
    // Retrieve the list of students linked to the teaching unit
    this.teachingUnitService.getTeachingUnitUsers(code!).subscribe(
      (data) => {
        console.log(data);
        for (let i = 0; i < data.length; i++) {
          if (data[i].number != null) {
            this.teachingUnitStudent.push(data[i]);
          }
        }
      },
      (error) => {
        if (error.status === 404) {
          console.log("Le code de l'UE est incorrect");
        } else {
          console.log(
            "Erreur lors de la récupèration des utilisateurs présents dans l'UE " +
              code
          );
        }
        this.error = error;
      }
    );
  }

  onSubmit() {
    this.teachingUnitService
      .addLabEvalution(this.code!, this.labEvaluation)
      .subscribe(
        (data) => {
          console.log(data);
          this.getAllLabEvaluations(this.code);
        },
        (error) => {
          console.log(error);
        }
      );
    // Clear inputs after submit
    this.labEvaluation = {};
    this.errorMessage = undefined;
  }

  onDateChange(startDateEntry: string, endDateEntry: string) {
    // Check if the dates are correct
    const startDate = new Date(startDateEntry);
    const endDate = new Date(endDateEntry);
    console.log('Lab: ', this.labEvaluation);
    if (endDate <= startDate) {
      this.errorMessage =
        'La date de fin doit être postérieure à la date de début.';
    } else {
      this.errorMessage = undefined;
    }
  }

  getAllLabEvaluations(code: string | undefined | null): void {
    this.labEvaluations = [];
    this.teachingUnitService
      .getAllLabEvaluations(code!)
      .pipe(
        switchMap((labEvaluation: any[]) => {
          return labEvaluation;
        }),
        toArray()
      )
      .subscribe(
        (labEvaluation: any[]) => {
          for (let i = 0; i < labEvaluation.length; i++) {
            console.log(labEvaluation[i]);
            console.log(JSON.stringify(labEvaluation[i]));
            const code = labEvaluation[i]['id'];
            console.log(code);
            const name = labEvaluation[i]['name'];
            const startDate = labEvaluation[i]['startDate'];
            const endDate = labEvaluation[i]['endDate'];
            this.labEvaluations.push({
              code: code,
              name: name,
              startDate: startDate,
              endDate: endDate,
            });
          }
          this.filterLabEvaluations();
        },
        (error) => {
          if (error.status === 404) {
            console.log("Le code de l'UE est incorrect");
          } else {
            console.log(
              "Erreur lors de la récupèration des évaluations pratiques de l'UE " +
                this.code
            );
          }
          this.error = error;
        }
      );
  }

  changeName() {
    this.teachingUnitService
      .changeName(this.code!, this.tempFormData.name)
      .subscribe(
        (data) => {
          console.log(data);
          if (data) {
            this.actualTeachingUnit.name = this.tempFormData.name;
            this.tempFormData.name = null;
            this.selectedForm = 0;
          }
        },
        (error) => {
          if (error.status === 404) {
            console.log("Le code de l'UE est incorrect");
          } else {
            console.log("Erreur lors du renommage de l'UE " + this.code);
          }
          this.error = error;
        }
      );
  }

  addUserToTeachingUnit(
    firstname: string,
    lastname: string,
    username: string,
    number: string
  ) {
    this.userService
      .createStudentsWithTeachingUnit(
        [
          {
            username: username,
            firstname: firstname,
            lastname: lastname,
            number: number,
          },
        ],
        this.code!
      )
      .subscribe(
        (data) => {
          console.log(data);
          if (data) {
            this.tempFormData.nom = null;
            this.tempFormData.prenom = null;
            this.tempFormData.number = null;
            this.selectedForm = 0;
            this.teachingUnitStudent = [];
            this.getTeachingUnitUsers(this.code);
          }
        },
        (error) => {
          if (error.status === 404) {
            console.log("Le code de l'UE est incorrect");
          } else {
            console.log(
              "Erreur lors de la création de l'évaluation pratique dans l'UE " +
                this.code
            );
          }
          this.error = error;
        }
      );
  }

  removeUserFromTeachingUnit(username: string) {
    this.userService.removeUserFromTeachingUnit(username, this.code!).subscribe(
      (data) => {
        console.log(data);
        this.selectedForm = 0;
        this.teachingUnitStudent = [];
        this.tempUserSelected = null;
        this.hoveredUser = null;
        this.getTeachingUnitUsers(this.code);
      },
      (error) => {
        console.log(error);
        this.error = error;
      }
    );
  }

  convertDateToText(numerique: string): string {
    try {
      // We decompose the yyyy-mm-dd date
      const [year, month, day] = numerique.split('-').map(Number);

      // Create a Date object
      const dateObj = new Date(year, month - 1, day);

      // Check that the date is valid
      if (isNaN(dateObj.getTime())) {
        throw new Error('Date invalide');
      }

      // Options for formatting the date in French
      const options: Intl.DateTimeFormatOptions = {
        weekday: 'long',
        day: 'numeric',
        month: 'long',
        year: 'numeric',
      };

      return dateObj.toLocaleDateString('fr-FR', options);
    } catch (error) {
      return 'Format de date invalide';
    }
  }

  isStudent(): boolean {
    return (
      this.loginService.hasRole('STUDENT') &&
      (!this.loginService.hasRole('TEACHER') ||
        !this.loginService.hasRole('ADMIN'))
    );
  }
}
