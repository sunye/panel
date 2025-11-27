import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { LabEvaluationService } from '../services/lab-evaluation.service';

interface TeachingUnit {
  code: string;
  name: string;
  students: Student[];
}

interface Student {
  username: string;
  firstName: string;
  lastName: string;
  email: string;
}

interface ManualGroup {
  groupName: string;
  studentUsernames: string[];
}

@Component({
  selector: 'app-create-project',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-project.component.html',
  styleUrl: './create-project.component.css'
})
export class CreateProjectComponent implements OnInit {
  // Étape 1: Informations de base du projet
  projectName: string = '';
  selectedTeachingUnit: string = '';
  teachingUnits: TeachingUnit[] = [];
  students: Student[] = [];
  
  // Étape 2: Configuration des groupes
  groupSize: number = 2;
  groupCreationMode: 'RANDOM' | 'MANUAL' = 'RANDOM';
  manualGroups: ManualGroup[] = [];
  
  // Étape 3: Projet de référence (pour fork)
  useReferenceProject: boolean = false;
  referenceProjectId: number | null = null;
  
  // Configuration GitLab (optionnel - si l'enseignant veut utiliser son propre token)
  usePersonalToken: boolean = false;
  gitlabToken: string = '';
  gitlabUsername: string = '';
  // Optional admin token to allow backend to create student accounts automatically
  gitlabAdminToken: string = '';
  
  // Dates
  startDate: string = '';
  endDate: string = '';
  
  // UI State
  currentStep: number = 1;
  loading: boolean = false;
  error: string | null = null;
  success: boolean = false;
  createdProjectDetails: any = null;
  
  // Pour la création manuelle des groupes
  availableStudents: Student[] = [];
  currentGroupName: string = '';
  currentGroupStudents: string[] = [];

  // Exposer Math pour le template
  Math = Math;

  constructor(
    private http: HttpClient,
    private router: Router,
    private teachingUnitService: TeachingUnitService,
    private labEvaluationService: LabEvaluationService
  ) {}

  ngOnInit(): void {
    this.loadTeachingUnits();
    // Initialiser les dates par défaut
    const today = new Date();
    this.startDate = this.formatDate(today);
    const endDateDefault = new Date(today);
    endDateDefault.setMonth(endDateDefault.getMonth() + 1);
    this.endDate = this.formatDate(endDateDefault);
  }

  formatDate(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  loadTeachingUnits(): void {
    this.loading = true;
    this.teachingUnitService.getAllTeachingUnits().subscribe({
      next: (units) => {
        this.teachingUnits = units;
        this.loading = false;
      },
      error: (err) => {
        console.error('Erreur lors du chargement des modules d\'enseignement:', err);
        this.error = 'Impossible de charger les modules d\'enseignement';
        this.loading = false;
      }
    });
  }

  onTeachingUnitChange(): void {
    if (this.selectedTeachingUnit) {
      this.loading = true;
      this.teachingUnitService.getTeachingUnitUsers(this.selectedTeachingUnit).subscribe({
        next: (users) => {
          // Filtrer uniquement les étudiants (exclure les enseignants)
          const studentUsernames = ['etudiant1', 'etudiant2', 'etudiant3', 'etudiant4', 'etudiant5', 'etudiant6'];
          this.students = users
            .filter((u: any) => {
              // Filtrer les utilisateurs dont le username commence par "etudiant" 
              // OU qui n'ont pas de rôle admin/teacher
              const username = u.username.toLowerCase();
              return !username.includes('admin') && 
                     !username.includes('teacher') && 
                     !username.includes('prof') &&
                     !username.includes('root');
            })
            .map((u: any) => ({
              username: u.username,
              firstName: u.firstname || u.firstName || '',
              lastName: u.lastname || u.lastName || '',
              email: u.email || u.username + '@example.com'
            }));
          this.availableStudents = [...this.students];
          this.loading = false;
          console.log('Étudiants chargés:', this.students);
        },
        error: (err) => {
          console.error('Erreur lors du chargement des étudiants:', err);
          this.error = 'Impossible de charger les étudiants du module';
          this.loading = false;
        }
      });
    }
  }

  nextStep(): void {
    if (this.validateCurrentStep()) {
      this.currentStep++;
      this.error = null;
    }
  }

  previousStep(): void {
    this.currentStep--;
    this.error = null;
  }

  validateCurrentStep(): boolean {
    switch (this.currentStep) {
      case 1:
        if (!this.projectName || !this.selectedTeachingUnit) {
          this.error = 'Veuillez remplir tous les champs obligatoires';
          return false;
        }
        if (!this.startDate || !this.endDate) {
          this.error = 'Veuillez spécifier les dates de début et de fin';
          return false;
        }
        if (new Date(this.startDate) >= new Date(this.endDate)) {
          this.error = 'La date de fin doit être postérieure à la date de début';
          return false;
        }
        // Permettre la création sans étudiants
        // if (this.students.length === 0) {
        //   this.error = 'Le module d\'enseignement doit contenir au moins un étudiant';
        //   return false;
        // }
        return true;
      
      case 2:
        // Si aucun étudiant, passer directement à l'étape suivante
        if (this.students.length === 0) {
          return true;
        }
        
        if (this.groupCreationMode === 'RANDOM') {
          if (this.groupSize < 1 || this.groupSize > this.students.length) {
            this.error = `La taille des groupes doit être entre 1 et ${this.students.length}`;
            return false;
          }
        } else {
          if (this.manualGroups.length === 0) {
            this.error = 'Vous devez créer au moins un groupe';
            return false;
          }
          // Vérifier que tous les étudiants sont assignés
          const assignedStudents = new Set<string>();
          this.manualGroups.forEach(group => {
            group.studentUsernames.forEach(username => assignedStudents.add(username));
          });
          if (assignedStudents.size !== this.students.length) {
            this.error = 'Tous les étudiants doivent être assignés à un groupe';
            return false;
          }
        }
        return true;
      
      case 3:
        if (this.useReferenceProject && !this.referenceProjectId) {
          this.error = 'Veuillez spécifier l\'ID du projet de référence';
          return false;
        }
        if (this.usePersonalToken && (!this.gitlabToken || !this.gitlabUsername)) {
          this.error = 'Veuillez renseigner votre nom d\'utilisateur et token GitLab';
          return false;
        }
        return true;
      
      default:
        return true;
    }
  }

  addManualGroup(): void {
    if (!this.currentGroupName) {
      this.error = 'Veuillez spécifier un nom pour le groupe';
      return;
    }
    if (this.currentGroupStudents.length === 0) {
      this.error = 'Le groupe doit contenir au moins un étudiant';
      return;
    }

    this.manualGroups.push({
      groupName: this.currentGroupName,
      studentUsernames: [...this.currentGroupStudents]
    });

    // Retirer les étudiants assignés de la liste disponible
    this.availableStudents = this.availableStudents.filter(
      s => !this.currentGroupStudents.includes(s.username)
    );

    // Réinitialiser
    this.currentGroupName = '';
    this.currentGroupStudents = [];
    this.error = null;
  }

  removeManualGroup(index: number): void {
    const group = this.manualGroups[index];
    // Remettre les étudiants dans la liste disponible
    const studentsToRestore = this.students.filter(s => 
      group.studentUsernames.includes(s.username)
    );
    this.availableStudents.push(...studentsToRestore);
    this.manualGroups.splice(index, 1);
  }

  toggleStudentInGroup(username: string): void {
    const index = this.currentGroupStudents.indexOf(username);
    if (index > -1) {
      this.currentGroupStudents.splice(index, 1);
    } else {
      this.currentGroupStudents.push(username);
    }
  }

  isStudentSelected(username: string): boolean {
    return this.currentGroupStudents.includes(username);
  }

  createProject(): void {
    if (!this.validateCurrentStep()) {
      return;
    }

    this.loading = true;
    this.error = null;

    // Récupérer le username depuis localStorage
    const currentUsername = localStorage.getItem('username');
    if (!currentUsername) {
      this.error = 'Utilisateur non authentifié. Veuillez vous reconnecter.';
      this.loading = false;
      return;
    }

    const requestBody: any = {
      name: this.projectName,
      startDate: this.startDate,
      endDate: this.endDate,
      teachingUnitCode: this.selectedTeachingUnit,
      groupSize: this.groupSize,
      groupCreationMode: this.groupCreationMode,
      teacherUsername: currentUsername
    };

    if (this.useReferenceProject && this.referenceProjectId) {
      requestBody.referenceProjectId = this.referenceProjectId;
    }

    if (this.groupCreationMode === 'MANUAL') {
      requestBody.manualGroups = this.manualGroups;
    }

    // Ajouter le token GitLab si l'enseignant utilise son propre token
    if (this.usePersonalToken && this.gitlabToken) {
      requestBody.gitlabToken = this.gitlabToken;
      requestBody.gitlabUsername = this.gitlabUsername;
    }
    // Ajouter un token admin si fourni (permet de créer des comptes étudiants manquants)
    if (this.gitlabAdminToken) {
      requestBody.gitlabAdminToken = this.gitlabAdminToken;
    }

    // Appeler l'endpoint backend
    this.http.post('http://localhost:8082/api/labEvaluations/with-groups', requestBody)
      .subscribe({
        next: (response: any) => {
          console.log('Projet créé avec succès:', response);
          this.success = true;
          this.createdProjectDetails = response;
          this.loading = false;
          this.currentStep = 4; // Étape de confirmation
        },
        error: (err) => {
          console.error('Erreur lors de la création du projet:', err);
          this.error = err.error?.error || 'Erreur lors de la création du projet';
          this.loading = false;
        }
      });
  }

  resetForm(): void {
    this.projectName = '';
    this.selectedTeachingUnit = '';
    this.students = [];
    this.groupSize = 2;
    this.groupCreationMode = 'RANDOM';
    this.manualGroups = [];
    this.useReferenceProject = false;
    this.referenceProjectId = null;
    this.currentStep = 1;
    this.success = false;
    this.error = null;
    this.createdProjectDetails = null;
    
    const today = new Date();
    this.startDate = this.formatDate(today);
    const endDateDefault = new Date(today);
    endDateDefault.setMonth(endDateDefault.getMonth() + 1);
    this.endDate = this.formatDate(endDateDefault);
  }

  goToProjectList(): void {
    this.router.navigate(['/teaching-units-management']);
  }

  onGroupModeChange(): void {
    // Réinitialiser les groupes manuels et la liste des étudiants disponibles
    this.manualGroups = [];
    this.availableStudents = [...this.students];
    this.currentGroupName = '';
    this.currentGroupStudents = [];
  }
}
