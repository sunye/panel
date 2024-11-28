import { Component } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { switchMap, toArray } from 'rxjs/operators';

@Component({
  selector: 'app-teaching-unit',
  standalone: true,
  imports: [NgFor],
  templateUrl: './teaching-unit.component.html',
  styleUrl: './teaching-unit.component.css'
})
export class TeachingUnitComponent {
  labEvaluations: any[] = [];
  code: string | null | undefined;

  constructor(public router: Router, private route: ActivatedRoute, public teachingUnitService: TeachingUnitService) { }

  goToProject(code: string | undefined): void {
    this.router.navigate(['/lab-evaluation', code]);
  }
  
  ngOnInit() {
    this.labEvaluations = [];
    this.code = this.route.snapshot.paramMap.get('id');
    console.log(this.code);
    this.teachingUnitService.getAllLabEvaluations(this.code!)
    .pipe(
      switchMap((labEvaluation: any[]) => {
        return labEvaluation;
      }),
      toArray()
    ).subscribe(
      (labEvaluation: any[]) => {
        for (let i=0; i < labEvaluation.length; i++) {
          const code = labEvaluation[i]['id'];
          console.log(code);
          const name = labEvaluation[i]['name'];
          this.labEvaluations.push({code: code, name: name});
        }
      }
    )
  }
}
