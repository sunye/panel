import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { switchMap, toArray } from 'rxjs/operators';
import { UserServiceService } from '../services/user-service.service';

@Component({
  selector: 'app-teaching-unit',
  standalone: true,
  imports: [NgFor, NgIf, FormsModule, CommonModule],
  templateUrl: './teaching-unit.component.html',
  styleUrl: './teaching-unit.component.css'
})
export class TeachingUnitComponent {
  labEvaluations: any[] = [];
  code: string | null | undefined;

  labEvaluation: any = {
    name: '',
    startDate: '',
    endDate: ''
  };

  
  selectedTable = 1;
  selectedForm = 0;
  actualTeachingUnit: any = {}
  tempFormData: any = {}
  tempUserSelected: any = null
  teachingUnitStudent: any[] = []
  errorMessage: string | undefined;
  error: string | undefined;

  filteredLabEvaluations = [...this.labEvaluations];
  selectedStatus: string = ''; // Value of selected label (expired, current, future)
  filterQuery = '';


  constructor(public router: Router, private route: ActivatedRoute, public teachingUnitService: TeachingUnitService, public userService: UserServiceService) { }


  // Fonction qui va filtrer la liste des évaluations
  filterLabEvaluations() {
    this.filteredLabEvaluations = this.labEvaluations.filter(evaluation => {
      const matchesName = evaluation.name.toLowerCase().includes(this.filterQuery.toLowerCase());
      const matchesStatus = this.selectedStatus ? this.isStatusMatching(evaluation) : true;
      return matchesName && matchesStatus;
    });
  }

  // Fonction pour filtrer selon l'étiquette sélectionnée
  filterByStatus(status: string) {
    this.selectedStatus = status;
    this.filterLabEvaluations();
  }

  // Fonction pour vérifier si l'évaluation correspond à l'étiquette sélectionnée
  isStatusMatching(evaluation: any): boolean {
    const currentDate = new Date();
    switch (this.selectedStatus) {
      case 'expired':
        return new Date(evaluation.endDate) < currentDate;
      case 'ongoing':
        return new Date(evaluation.startDate) <= currentDate && new Date(evaluation.endDate) >= currentDate;
      case 'upcoming':
        return new Date(evaluation.startDate) > currentDate;
      default:
        return true;
    }
  }

   // Méthode pour réinitialiser le filtre d'étiquette
   clearStatusFilter() {
    this.selectedStatus = '';
    this.filterLabEvaluations();
  }

  goToProject(code: string | undefined): void {
    localStorage.setItem('teachingUnitCode', this.code!);
    this.router.navigate(['/lab-evaluation'], {queryParams: {id: code}});
  }
  
  ngOnInit() {
    this.labEvaluations = [];
    // Récuperation du l'id du teaching unit
    this.route.queryParams.subscribe(params => {
      this.code = params['id'];
    });
    console.log(this.code);
    this.getTeachingData(this.code);
    this.getAllLabEvaluations(this.code);
  }

  getTeachingData(code: string | undefined | null){
    this.teachingUnitService.getData(code!).subscribe(
      data => {
        console.log(data);
        if(data != null){
          this.actualTeachingUnit = {code: data.code, name: data.name}
        } 
      },
      error => {
        if (error.status === 404) {
          console.log("Le code de l'UE est incorrect");
        } else {
          console.log("Erreur lors de la récupèration de l'UE "+code);
        }
        
        this.error = error;
      }
    );
    this.getTeachingUnitUsers(code);
  }

  getTeachingUnitUsers(code: string | undefined | null){
    // Récupération de la liste d'étudiants lié à la teaching unit
    this.teachingUnitService.getTeachingUnitUsers(code!).subscribe(
      data => {
        console.log(data);
        for(let i=0; i < data.length; i++){
          if(data[i].number != null){
            this.teachingUnitStudent.push(data[i])
          }
        }
      },
      error => {
        if (error.status === 404) {
          console.log("Le code de l'UE est incorrect");
        } else {
          console.log("Erreur lors de la récupèration des utilisateurs présents dans l'UE "+code);
        }
        this.error = error;
      }
    );
  }

  onSubmit() {
    this.teachingUnitService.addLabEvalution(this.code!, this.labEvaluation).subscribe(
      data => {
        console.log(data);
        this.getAllLabEvaluations(this.code);
      },
      error => {
        console.log(error);
      }
    );
    // Clear les inputs après avoir submit
    this.labEvaluation = {};
    this.errorMessage = undefined;
  }

  onDateChange(startDateEntry: string, endDateEntry: string) {
    // Check si les dates sont correct
    const startDate = new Date(startDateEntry);
    const endDate = new Date(endDateEntry);
    console.log('Lab: ', this.labEvaluation);
    if (endDate <= startDate) {
      this.errorMessage = 'La date de fin doit être postérieure à la date de début.';
    } else {
      this.errorMessage = undefined;
    }
  }

  getAllLabEvaluations(code: string | undefined | null): void{
    this.labEvaluations = [];
    this.teachingUnitService.getAllLabEvaluations(code!)
    .pipe(
      switchMap((labEvaluation: any[]) => {
        return labEvaluation;
      }),
      toArray()
    ).subscribe(
      (labEvaluation: any[]) => {
        for (let i=0; i < labEvaluation.length; i++) {
          console.log(labEvaluation[i]);
          console.log(JSON.stringify(labEvaluation[i]));
          const code = labEvaluation[i]['id'];
          console.log(code);
          const name = labEvaluation[i]['name'];
          const startDate = labEvaluation[i]['startDate'];
          const endDate = labEvaluation[i]['endDate'];
          this.labEvaluations.push({code: code, name: name, startDate: startDate, endDate: endDate});
        }
        this.filterLabEvaluations();
      }, 
      error => {
        if (error.status === 404) {
          console.log("Le code de l'UE est incorrect");
        } else {
          console.log("Erreur lors de la récupèration des évaluations pratiques de l'UE "+this.code);
        }
        this.error = error;
      }
    )
  }

  changeName() {
    this.teachingUnitService.changeName(this.code!, this.tempFormData.name).subscribe(
      data => {
        console.log(data);
        if(data){
          this.actualTeachingUnit.name = this.tempFormData.name;
          this.tempFormData.name = null;
          this.selectedForm = 0;
        }
      },
      error => {
        if (error.status === 404) {
          console.log("Le code de l'UE est incorrect");
        } else {
          console.log("Erreur lors du renommage de l'UE "+this.code);
        }
        this.error = error;
      }
    );
  }

  addUserToTeachingUnit(name: string, username: string, number: string){
    this.userService.createStudentsWithTeachingUnit([{username: username+" "+name.toUpperCase(), number: number }], this.code!).subscribe(
      data => {
        console.log(data);
        if(data){
          this.tempFormData.nom = null;
          this.tempFormData.prenom = null;
          this.tempFormData.number = null;
          this.selectedForm = 0;
          this.teachingUnitStudent = [];
          this.getTeachingUnitUsers(this.code)
        }
      },
      error => {
        if (error.status === 404) {
          console.log("Le code de l'UE est incorrect");
        } else {
          console.log("Erreur lors de la création de l'évaluation pratique dans l'UE "+this.code);
        }
        this.error = error;
      }
    );
  }

  suppUserFromTeachingUnit(username: string){
    this.userService.suppUserFromTeachingUnit(username, this.code!).subscribe(
      data => {
        console.log(data);
        if(data){
          this.selectedForm = 0;
          this.teachingUnitStudent = [];
          this.tempUserSelected = null;
          this.getTeachingUnitUsers(this.code)

        }
      },
      error => {
        console.log(error);
        this.error = error;
      }
    );
  }

  convertDateToText(numerique: string): string {
    try {
      // On décompose la date jj-mm-aaaa
      const [year, month, day] = numerique.split('-').map(Number);
  
      // On crée un objet Date (les mois commencent à 0 en JavaScript)
      const dateObj = new Date(year, month - 1, day);
  
      // On vérifie si la date est valide
      if (isNaN(dateObj.getTime())) {
        throw new Error("Date invalide");
      }
  
      // Options pour formater la date en français
      const options: Intl.DateTimeFormatOptions = {
        weekday: 'long',
        day: 'numeric',
        month: 'long',
        year: 'numeric',
      };
  
      return dateObj.toLocaleDateString('fr-FR', options);
    } catch (error) {
      return "Format de date invalide";
    }
  }

  isExpired(startDate: string, endDate: string): boolean {
    const today = new Date();
    const end = new Date(endDate);
    return end < today;
  }

  isOngoing(startDate: string, endDate: string): boolean {
    const today = new Date();
    const start = new Date(startDate);
    const end = new Date(endDate);
    return start <= today && end >= today;
  }

  isUpcoming(startDate: string, endDate: string): boolean {
    const today = new Date();
    const start = new Date(startDate);
    return start > today;
  }
  
}
