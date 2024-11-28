import { Component } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { Router } from '@angular/router';
import { UserServiceService } from '../services/user-service.service';
import { switchMap, toArray } from 'rxjs/operators';


@Component({
  selector: 'app-home',
  standalone: true,
  imports: [NgFor],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css'
})
export class HomeComponent {
  
  teachingUnits: any[] = [];

  constructor(public router: Router, public userService: UserServiceService) { }

  goToProject(code: string | undefined): void {
    this.router.navigate(['/teaching-unit'], {queryParams: {id: code}});
  }

  ngOnInit() {
    console.log(localStorage.getItem('username'));
    this.userService.getAllTeachingUnit(localStorage.getItem('username')!)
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
      }
    )
  }
}
