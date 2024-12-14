import { Component } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { switchMap, toArray } from 'rxjs/operators';

@Component({
  selector: 'app-teaching-unit',
  standalone: true,
  imports: [NgFor, NgIf, FormsModule],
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

  errorMessage: string | undefined;

  constructor(public router: Router, private route: ActivatedRoute, public teachingUnitService: TeachingUnitService) { }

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
    this.getAllLabEvaluations(this.code);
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
      }
    )
  }
}
