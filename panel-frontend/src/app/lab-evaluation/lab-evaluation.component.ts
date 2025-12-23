import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { LabEvaluationService } from '../services/lab-evaluation.service';
import { switchMap, toArray } from 'rxjs/operators';
import { forkJoin } from 'rxjs';
import { GitlabApiService } from '../services/gitlab-api.service';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { AppComponent } from '../app.component';
import { User } from '../User';
import { LoginServiceService } from '../services/login-service.service';

@Component({
  selector: 'app-lab-evaluation',
  standalone: true,
  imports: [NgFor, FormsModule, NgIf, CommonModule],
  templateUrl: './lab-evaluation.component.html',
  styleUrl: './lab-evaluation.component.css',
})
export class LabEvaluationComponent {
  students: any[] = [];
  studentsFound: any[] = [];
  studentsNotFound: any[] = [];
  studentsFoundButNotInList: any[] = [];
  projectId: string | undefined;
  projectChoice: string = 'input'; // 'input' ou 'search'
  projectDescription: string = '';
  token = localStorage.getItem('gitlabToken');
  showStudentList: boolean = false;
  showFormGitRef: boolean = false;
  error: string | undefined;
  labId: string | null | undefined;
  labName: string | null | undefined;
  actualLabEvalutation: any = {};
  tempData: any = {};
  errorMessage: string | undefined;
  errorGit: string | undefined;

  gitlabProject: any = {
    id: '',
    name: '',
    description: '',
  };
  gitlabUser: User = new User();
  data: any[] = [];
  result: any = [];
  description: boolean = false;

  filteredGitlabProjects = [...this.data];
  filterQuery = '';
  filterType: 'name' | 'description' = 'description'; // By default, filter by description

  selectedTable = 0;
  lastSelectedTable = 0;

  selectedForm = 0;
  loading: boolean = false;

  teachingUnitCode = localStorage.getItem('teachingUnitCode');

  currentPage: number = 1;
  itemsPerPage: number = 5; // Number of items per page
  totalItems: number = 0; // Total number of items
  totalPages: number = 0; // Total number of pages
  displayedProjects: any[] = [];

  constructor(
    public router: Router,
    private route: ActivatedRoute,
    public labEvaluationService: LabEvaluationService,
    public teachingUnitService: TeachingUnitService,
    public apiService: GitlabApiService,
    public appComponent: AppComponent,
    private serviceApi: GitlabApiService,
    private loginService: LoginServiceService
  ) {}

  ngOnInit() {
    this.gitlabUser.token = this.token!;
    console.log(this.gitlabUser.token);
    // Récupération de la liste d'étudiants lié à la teaching unit
    this.teachingUnitService
      .getTeachingUnitUsers(this.teachingUnitCode!)
      .subscribe(
        (data) => {
          console.log(data);
          for (let i = 0; i < data.length; i++) {
            if (data[i].number != null) {
              this.students.push(data[i]);
            }
          }
        },
        (error) => {
          console.log(error);
          this.error = error;
        }
      );

    // Récuperation du l'id du lab-evaluation et du projet git associé
    this.route.queryParams.subscribe((params) => {
      this.labId = params['id'];
    });
    console.log(this.labId);
    this.labEvaluationService.getGitLabProjectReference(this.labId!).subscribe(
      (data) => {
        console.log(data);
        console.log(data.id);
        this.gitlabProject = data;
        this.getProjectsLinkedToBaseProject(data.id);
      },
      (error) => {
        console.log(error);
        switch (error.status) {
          case 404:
            const errorDetails = error.error.details;
            if (errorDetails === 'LabEvaluations') {
              console.log(
                "Aucune évaluation pratique ne correspond à l'identifiant : " +
                  this.labId
              );
              this.error =
                'Erreur lors de la récupèration du projet gitlab configuré pour cette évaluation';
            } else {
              this.error =
                "Il n'y a pas de projet gitlab configuré pour cette évaluation, veuillez en renseigner un à l'aide du formulaire ci-dessous";
              this.showFormGitRef = true;
            }

            break;
          default:
            console.log("Une erreur inattendue s'est produite.");
            break;
        }
      }
    );

    // Récupération des attributs du lab-evaluation
    this.labEvaluationService.getData(this.labId!).subscribe(
      (data) => {
        console.log(data);
        if (data != null) {
          this.actualLabEvalutation = {
            name: data.name,
            startDate: data.startDate,
            endDate: data.endDate,
          };
        }
      },
      (error) => {
        console.log(error);
        this.error = error;
        if (error.status === 404) {
          console.log(
            "Aucune évaluation pratique ne correspond à l'identifiant : " +
              this.labId
          );
        } else {
          console.log("Une erreur inattendue s'est produite.");
        }
      }
    );
  }

  onSubmit() {
    this.loading = true;
    console.log('Token', this.gitlabUser.token);
    let observable = null;
    // First we get the user id
    observable = this.serviceApi.getUserIdByUsername(this.gitlabUser).pipe(
      switchMap((response) => {
        this.gitlabUser.id = response[0]['id'];
        // Then we get the projects
        return this.serviceApi.getUserMembershipProjects(this.gitlabUser);
      })
    );

    observable.subscribe(
      (response) => {
        this.data = response;

        this.filteredGitlabProjects = [...this.data];
        this.totalItems = this.filteredGitlabProjects.length;
        this.totalPages = Math.ceil(this.totalItems / this.itemsPerPage);
        this.updatePaginationData();

        console.log(this.data.length + ' data length');
        this.loading = false;
      },
      (error) => {
        console.log('Error ', error);
        //this.error = 'Erreur lors de la récupération des données';
        this.loading = false;
      }
    );
  }

  filterGitlabProjects() {
    this.filteredGitlabProjects = this.data.filter((project) => {
      if (this.filterType === 'name') {
        if (project['name'] != null) {
          return project['name']
            .toLowerCase()
            .includes(this.filterQuery.toLowerCase());
        } else {
          return this.filterQuery == '';
        }
      } else if (this.filterType === 'description') {
        if (project['description'] != null) {
          return project['description']
            .toLowerCase()
            .includes(this.filterQuery.toLowerCase());
        } else {
          return this.filterQuery == '';
        }
      }
      return false;
    });
    console.log('taille', this.filteredGitlabProjects.length);

    this.updatePaginationData();
  }

  updatePaginationData() {
    this.totalItems = this.filteredGitlabProjects.length;
    this.totalPages = Math.ceil(this.totalItems / this.itemsPerPage);
    this.updatePagedProjects();
  }

  updatePagedProjects() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    const endIndex = startIndex + this.itemsPerPage;
    this.displayedProjects = this.filteredGitlabProjects.slice(
      startIndex,
      endIndex
    );
  }

  changePage(page: number) {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
      this.updatePagedProjects();
    }
  }

  searchByDescription() {
    this.loading = true;
    this.result = [];

    for (let i = 0; i < this.data.length; i++) {
      if (
        this.data[i]['description'] != null &&
        this.data[i]['description']
          .toUpperCase()
          .includes(this.projectDescription?.toUpperCase())
      ) {
        this.result.push(this.data[i]);
      }
      if (
        this.data[i]['description'] == null &&
        this.projectDescription == ''
      ) {
        this.result.push(this.data[i]);
      }
    }

    this.loading = false;
    this.description = true;
    console.log(this.result.length + ' resu length');
  }

  goToProject(projectId: string | undefined): void {
    this.router.navigate(['/project-monitoring'], {
      queryParams: { id: projectId },
    });
  }

  setProjectReference() {
    this.error = undefined;

    // Modifier la description pour rester cohérent avec gitlab

    this.getProjectDescription(
      this.gitlabProject.id,
      this.gitlabProject.description
    );

    // Mettre le projet git renseigné dans le lab evaluation
    this.labEvaluationService
      .setGitLabProjectReference(this.labId!, this.gitlabProject)
      .subscribe(
        (data) => {
          console.log(data);
          this.showFormGitRef = false;
          this.getProjectsLinkedToBaseProject(this.gitlabProject.id);
        },
        (error) => {
          console.log(error);
          this.error = error;
          this.showFormGitRef = false;
          if (error.status === 404) {
            console.log(
              "Aucune évaluation pratique ne correspond à l'identifiant : " +
                this.labId
            );
          } else {
            console.log("Une erreur inattendue s'est produite.");
          }
        }
      );
  }

  getProjectsLinkedToBaseProject(projectId: string) {
    // Reinit variables
    this.studentsFound = []; // students found who are in the list
    this.studentsNotFound = []; // students who are in the list but not found
    this.studentsFoundButNotInList = []; // students found who are not in the list
    this.error = undefined;
    this.showStudentList = false;

    this.apiService
      .getProjectForks(projectId, this.token!)
      .pipe(
        switchMap((forks) => {
          let membersWithUrls = [];
          for (let i = 0; i < forks.length; i++) {
            const f = forks[i];
            const fork_url = f['web_url'];
            const fork_id = f['id'];
            const membersRequest = this.apiService
              .makeGetHttpRequest(f['_links']['members'], this.token!)
              .pipe(
                switchMap((members: any[]) => {
                  // Pour chaque membre, on crée un couple [membre, webUrl]
                  return members.map((member) => ({
                    member, // Le membre
                    fork_url, // L'URL du projet
                    fork_id, // L'id du fork
                  }));
                }),
                toArray() // Cast vers un tableau d'observable pour récupérer l'ensemble des membres d'un fork
              );
            membersWithUrls.push(membersRequest);
          }
          return forkJoin(membersWithUrls);
        })
      )
      .subscribe(
        (membersWithUrls: any[]) => {
          // Tableau contenant chaque fork et à l'intérieur y'a un tableau de couple pour chaque membre du fork
          for (let i = 0; i < membersWithUrls.length; i++) {
            for (let j = 0; j < membersWithUrls[i].length; j++) {
              const number = membersWithUrls[i][j]['member']['username'];
              const name = membersWithUrls[i][j]['member']['name'];
              const url = membersWithUrls[i][j]['fork_url'];
              const forkId = membersWithUrls[i][j]['fork_id'];
              let status: any;

              // Récupération les pipelines associé au fork pour avoir le status du dernier pipeline
              this.apiService
                .getProjectPipelines(forkId, this.token!)
                .subscribe(
                  (data) => {
                    // Latest pipe, if there is one
                    if (data.length != 0) {
                      status = data[0]['status'];
                    } else {
                      status = 'Not setup';
                    }

                    // Check if we find student not in the list given but still in project fork
                    if (this.findStudentId(number, this.students)) {
                      // Ajout des informations du membre à la liste studentsFound
                      this.studentsFound.push({
                        number: number,
                        name: name,
                        url: url,
                        forkId: forkId,
                        status: status,
                      });
                    } else {
                      // Ajout des informations du membre à la liste studentsFoundButNotInList
                      this.studentsFoundButNotInList.push({
                        number: number,
                        name: name,
                        url: url,
                        forkId: forkId,
                        status: status,
                      });
                    }
                  },
                  (error) => {
                    console.log(error);
                    this.error = error;
                  }
                );
            }
          }
          this.showStudentList = true;
        },
        (error) => {
          console.error(
            `Erreur lors de la récupération des forks ou des membres, le projet renseigné est peut être incorrect (token ou id invalide) :`,
            error
          );
          this.error = `Erreur lors de la récupération des forks ou des membres, le projet renseigné est peut être incorrect (token ou id invalide) : ${JSON.stringify(
            error
          )}`;
        }
      );
  }

  // returns true if id is in the list of students false otherwise
  private findStudentId(id: string, students: any[]): boolean {
    let i = 0;
    let found = false;
    while (!found && i < students.length) {
      if (students[i].number != undefined) {
        found = students[i].number == id;
      } else {
        found = students[i]['Identifiant'] == id;
      }
      i += 1;
    }
    return found;
  }

  public doTheStudentsNotFoundList() {
    this.studentsNotFound = [];
    this.students.forEach((s) => {
      if (!this.findStudentId(s.number, this.studentsFound)) {
        const number = s.number;
        console.log(s);
        const name = s.firstname + ' ' + s.lastname;
        this.studentsNotFound.push({ number: number, name: name });
      }
    });
  }

  private getProjectDescription(id: string, actualDescription: string) {
    // Modifier la description pour rester cohérent avec gitlab
    this.apiService.getProjectData(id, this.token!).subscribe(
      (data) => {
        console.log(data);
        if (actualDescription != data.description) {
          if (data.description == '') {
            this.gitlabProject.description = null;
          }
          this.gitlabProject.description = data.description;
        }
      },
      (error) => {
        console.log(error);
        this.errorGit = 'Error ' + error.status + ' ' + error.statusText;
        if (error.status === 404) {
          console.log(
            "Aucun de vos projet gitlab ne correspond à l'identifiant : " + id
          );
          this.errorGit =
            "Aucun de vos projet gitlab ne correspond à l'identifiant : " + id;
        } else {
          console.log("Une erreur inattendue s'est produite.");
        }
      }
    );
  }

  onDateChange(startDateEntry: string, endDateEntry: string) {
    // Check si les dates sont correct
    const startDate = new Date(startDateEntry);
    const endDate = new Date(endDateEntry);
    console.log('Lab: ', this.actualLabEvalutation);
    if (endDate <= startDate) {
      this.errorMessage =
        'La date de fin doit être postérieure à la date de début.';
    } else {
      this.errorMessage = undefined;
    }
  }

  changeName() {
    this.labEvaluationService
      .changeName(this.labId!, this.tempData.name)
      .subscribe(
        (data) => {
          console.log(data);
          if (data) {
            this.actualLabEvalutation.name = this.tempData.name;
            this.tempData.name = null;
            this.selectedForm = 0;
          }
        },
        (error) => {
          console.log(error);
          this.error = error;
          if (error.status === 404) {
            console.log(
              "Aucune évaluation pratique ne correspond à l'identifiant : " +
                this.labId
            );
          } else {
            console.log("Une erreur inattendue s'est produite.");
          }
        }
      );
  }

  changeStartDate() {
    this.labEvaluationService
      .changeStartDate(this.labId!, this.tempData.startDate)
      .subscribe(
        (data) => {
          console.log(data);
          if (data) {
            this.actualLabEvalutation.startDate = this.tempData.startDate;
            this.tempData.startDate = null;
            this.selectedForm = 0;
          }
        },
        (error) => {
          console.log(error);
          this.error = error;
          switch (error.status) {
            case 404:
              console.log(
                "Aucune évaluation pratique ne correspond à l'identifiant : " +
                  this.labId
              );
              break;
            case 400:
              console.log(
                'La date de début doit être antérieure à la date de fin'
              );
              break;
            default:
              console.log("Une erreur inattendue s'est produite.");
              break;
          }
        }
      );
  }

  changeEndDate() {
    this.labEvaluationService
      .changeEndDate(this.labId!, this.tempData.endDate)
      .subscribe(
        (data) => {
          console.log(data);
          if (data) {
            this.actualLabEvalutation.endDate = this.tempData.endDate;
            this.tempData.endDate = null;
            this.selectedForm = 0;
          }
        },
        (error) => {
          console.log(error);
          this.error = error;
          switch (error.status) {
            case 404:
              console.log(
                "Aucune évaluation pratique ne correspond à l'identifiant : " +
                  this.labId
              );
              break;
            case 400:
              console.log(
                'La date de fin doit être postérieure à la date de début'
              );
              break;
            default:
              console.log("Une erreur inattendue s'est produite.");
              break;
          }
        }
      );
  }

  changeGitReferenceProject() {
    this.tempData.description = this.gitlabProject.description;
    this.getProjectDescription(
      this.tempData.id,
      this.gitlabProject.description
    );
    if (this.tempData.description != this.gitlabProject.description) {
      let newGitProject: any = {
        id: this.tempData.id,
        description: this.gitlabProject.description,
      };
      console.log(newGitProject.description);
      this.labEvaluationService
        .changeGitReferenceProject(this.labId!, newGitProject)
        .subscribe(
          (data) => {
            console.log(data);
            if (data) {
              this.gitlabProject.id = this.tempData.id;
              this.getProjectDescription(
                this.gitlabProject.id,
                this.gitlabProject.description
              );
              this.tempData.id = null;
              this.selectedForm = 0;
              this.selectedTable = 0;
              this.error = undefined;
              this.errorGit = undefined;
              this.getProjectsLinkedToBaseProject(this.gitlabProject.id);
            }
          },
          (error) => {
            console.log(error);
            this.errorGit = 'Error ' + error.status + ' ' + error.statusText;
            if (error.status === 404) {
              console.log(
                "Aucune évaluation pratique ne correspond à l'identifiant : " +
                  this.labId
              );
            } else {
              console.log("Une erreur inattendue s'est produite.");
            }
          }
        );
    } else {
      this.apiService.getProjectData(this.tempData.id, this.token!).subscribe(
        (data) => {
          console.log(data);
          if (this.gitlabProject.description != data.description) {
            this.gitlabProject.description = data.description;
          }
          let newGitProject: any = {
            id: this.tempData.id,
            description: this.gitlabProject.description,
          };
          this.labEvaluationService
            .changeGitReferenceProject(this.labId!, newGitProject)
            .subscribe(
              (data) => {
                console.log(data);
                if (data) {
                  this.gitlabProject.id = this.tempData.id;
                  this.getProjectDescription(
                    this.gitlabProject.id,
                    this.gitlabProject.description
                  );
                  // this.tempData.description = null;
                  this.tempData.id = null;
                  this.selectedForm = 0;
                  this.selectedTable = 0;
                  this.error = undefined;
                  this.errorGit = undefined;
                  this.getProjectsLinkedToBaseProject(this.gitlabProject.id);
                }
              },
              (error) => {
                console.log(error);
                this.errorGit =
                  'Error ' + error.status + ' ' + error.statusText;
                if (error.status === 404) {
                  console.log(
                    "Aucune évaluation pratique ne correspond à l'identifiant : " +
                      this.labId
                  );
                } else {
                  console.log("Une erreur inattendue s'est produite.");
                }
              }
            );
        },
        (error) => {
          console.log(error);
          this.errorGit = 'Error ' + error.status + ' ' + error.statusText;
          if (error.status === 404) {
            console.log(
              "Aucun de vos projet gitlab ne correspond à l'identifiant : " +
                this.tempData.id
            );
            this.errorGit =
              "Aucun de vos projet gitlab ne correspond à l'identifiant : " +
              this.tempData.id;
          } else {
            console.log("Une erreur inattendue s'est produite.");
          }
        }
      );
    }
  }

  selectedTableHandling() {
    if (this.selectedTable != 4) {
      this.lastSelectedTable = this.selectedTable;
      this.selectedTable = 4;
    } else {
      this.selectedTable = this.lastSelectedTable;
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
