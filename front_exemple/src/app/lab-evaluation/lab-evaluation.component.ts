import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { LabEvaluationService} from '../services/lab-evaluation.service';
import { switchMap, toArray } from 'rxjs/operators';
import { forkJoin } from 'rxjs';
import { GitlabApiService } from '../services/gitlab-api.service';
import { TeachingUnitService } from '../services/teaching-unit.service';


@Component({
  selector: 'app-lab-evaluation',
  standalone: true,
  imports: [NgFor, FormsModule, NgIf, CommonModule],
  templateUrl: './lab-evaluation.component.html',
  styleUrl: './lab-evaluation.component.css'
})
export class LabEvaluationComponent {
  students: any[] = [];
  studentsFound: any[] = []
  studentsNotFound: any[] = []
  studentsFoundButNotInList: any[] = []
  projectId: string | undefined;
  // token: string = "";
  //temporaire le temps de stocker le token quelque part en front ou back
  token: string = "glpat-oqQAiB7sZtWuNt3jTc9N";
  showStudentList: boolean = false;
  showFormGitRef: boolean = false;
  error: string | undefined;
  labId: string | null | undefined;
  selectedTable = 0;
  teachingUnitCode = localStorage.getItem('teachingUnitCode');

  constructor(public router: Router, private route: ActivatedRoute, public labEvaluationService: LabEvaluationService, public teachingUnitService: TeachingUnitService , public apiService: GitlabApiService){ }

  gitlabProject: any = {
    id: '',
    description: ''
  }

  ngOnInit() {
    // Récupération de la liste d'étudiants lié à la teaching unit
    this.teachingUnitService.getTeachingUnitUsers(this.teachingUnitCode!).subscribe(
      data => {
        console.log(data);
        for(let i=0; i < data.length; i++){
          if(data[i].number != null){
            this.students.push(data[i])
            // console.log(data[i])
          }
        }
        // console.log(this.students)
      },
      error => {
        console.log(error);
        this.error = error;
      }
    );

    // Récuperation du l'id du lab-evaluation et du projet git associé
    this.route.queryParams.subscribe(params => {
      this.labId = params['id'];
    });
    console.log(this.labId)
    this.labEvaluationService.getGitLabProjectReference(this.labId!).subscribe(
      data => {
        console.log(data);
        console.log(data.id);
        if(data.id != null){
          this.gitlabProject = data;
          this.getProjectLinkToBaseProject(data.id);
        }else{
          this.error = 'Il n\'y a pas de projet gitlab setup veuillez en renseigner un !!!!'
          this.showFormGitRef = true;
        }
      },
      error => {
        console.log(error);
        this.error = error;
      }
    );
  }

  goToProject(projectId: string | undefined): void {
    this.router.navigate(['/project-monitoring'], {queryParams: {id: projectId}});
  }

  setProjectReference(){
    this.error = undefined;
    this.labEvaluationService.setGitLabProjectReference(this.labId!, this.gitlabProject).subscribe(
      data => {
        console.log(data);
        this.showFormGitRef = false;
        this.getProjectLinkToBaseProject(this.gitlabProject.id);
      },
      error => {
        console.log(error);
        this.error = error;
      }
    );
  }

  getProjectLinkToBaseProject(projectId: string){
    // Reinit variables
    this.studentsFound = [];
    this.studentsNotFound = [];
    this.studentsFoundButNotInList = [];
    this.error = undefined;
    this.showStudentList = false;

    this.apiService.getProjectForks(projectId,this.token)
    .pipe(
      switchMap((forks) => {
        let membersWithUrls = []
        for (let i=0; i < forks.length; i++) {
          const f = forks[i];
          const fork_url = f['web_url']
          const fork_id = f['id'];
          const membersRequest = this.apiService.makeGetHttpRequest(f['_links']['members'], this.token).pipe(
            switchMap((members: any[]) => {
              // Pour chaque membre, on crée un couple [membre, webUrl]
              return members.map(member => ({
                member,   // Le membre
                fork_url,  // L'URL du projet
                fork_id // L'id du fork
              }));
            }),
            toArray() // Cast vers un tableau d'observable pour récupérer l'ensemble des membres d'un fork
          );
          membersWithUrls.push(membersRequest);
        }
        return forkJoin(membersWithUrls);
      })
    ).subscribe(
      (membersWithUrls: any[]) => {
        // Tableau contenant chaque fork et à l'intérieur y'a un tableau de couple pour chaque membre du fork
        for (let i=0; i < membersWithUrls.length; i++) {
          for (let j=0; j < membersWithUrls[i].length; j++) {
            const number = membersWithUrls[i][j]['member']['username'];
            const name = membersWithUrls[i][j]['member']['name'];
            const url = membersWithUrls[i][j]['fork_url'];
            const forkId = membersWithUrls[i][j]['fork_id'];
            // console.log("oui "+number)

            // Check if we find student not in the list given but still in project fork
            if(this.findStudentId(number, this.students)){
              // Ajouter les informations du membre à la liste `studentsFound`
              this.studentsFound.push({number: number, name: name, url: url, forkId: forkId });
            }else{
              // Ajouter les informations du membre à la liste `studentsFoundButNotInList`
              this.studentsFoundButNotInList.push({number: number, name: name, url: url, forkId: forkId });
            }
          }
        }
        this.students.forEach(s => {
          if(!this.findStudentId(s.number, this.studentsFound)) {
            const number = s.number;
            const name = s.username;
            this.studentsNotFound.push({number: number, name: name});
          }
        })
        this.showStudentList = true;
      },
      (error) => {
        console.error('Erreur lors de la récupération des forks ou des membres:', error);
        this.error = 'Erreur lors de la récupération des forks ou des membres:\n'+JSON.stringify(error);
      }
    );
  }

  // returns true if id is in the list of students false otherwise
  private findStudentId (id: string, students: any[]): boolean {
    let i = 0;
    let found = false;
    while (!found && i < students.length)  {
      // console.log("fdind "+id+" "+students[i].number)
      if(students[i].number != undefined){
        found = students[i].number == id;
      }else{
        found = students[i]["Identifiant"] == id;
      }
      i += 1;
    }
    // console.log(found)
    return found;
  }
}
