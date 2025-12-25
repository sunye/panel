import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { LabEvaluationService } from '../services/lab-evaluation.service';
import { GitlabApiService } from '../services/gitlab-api.service';
import { UserProfileService } from '../services/user-profile.service';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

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
  gitlabUsername?: string;
  gitlabAccountExists?: boolean;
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
    private labEvaluationService: LabEvaluationService,
    private gitlabApiService: GitlabApiService,
    private userProfileService: UserProfileService
  ) { }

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
              email: u.email || u.username + '@example.com',
              gitlabUsername: u.username // Default to student number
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

    // 1. Update student profiles first to ensure backend has correct GitLab usernames
    this.updateStudentProfiles().subscribe({
      next: () => {
        // 2. Proceed with project creation
        this.proceedWithProjectCreation(currentUsername);
      },
      error: (err) => {
        console.error('Error updating student profiles:', err);
        // We continue even if profile update fails, hoping backend has correct data or defaults work
        this.proceedWithProjectCreation(currentUsername);
      }
    });
  }

  updateStudentProfiles() {
    const studentsToUpdate = this.students.filter(s => s.gitlabUsername);
    if (studentsToUpdate.length === 0) {
      return of([]);
    }

    const updates = studentsToUpdate.map(student =>
      this.userProfileService.updateGitLabToken(student.username, '', student.gitlabUsername!)
        .pipe(catchError(err => {
          console.error(`Failed to update profile for ${student.username}`, err);
          return of(null); // Continue even if one fails
        }))
    );

    return forkJoin(updates);
  }

  proceedWithProjectCreation(currentUsername: string) {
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

  // Verify GitLab accounts exist
  verifyGitLabAccounts(): void {
    this.loading = true;
    this.error = null;

    const studentsWithGitlab = this.students.filter(s => s.gitlabUsername);

    if (studentsWithGitlab.length === 0) {
      this.error = 'Aucun étudiant n\'a de nom d\'utilisateur GitLab configuré';
      this.loading = false;
      return;
    }

    let checkedCount = 0;
    let existsCount = 0;
    let missingCount = 0;

    studentsWithGitlab.forEach(student => {
      this.gitlabApiService.checkUserExists(student.gitlabUsername!).subscribe({
        next: (exists: boolean) => {
          student.gitlabAccountExists = exists;
          if (exists) existsCount++;
          else missingCount++;

          checkedCount++;
          this.checkVerificationCompletion(checkedCount, studentsWithGitlab.length, existsCount, missingCount);
        },
        error: (err: any) => {
          console.error(`Error checking GitLab account for ${student.gitlabUsername}:`, err);
          student.gitlabAccountExists = false;
          missingCount++;

          checkedCount++;
          this.checkVerificationCompletion(checkedCount, studentsWithGitlab.length, existsCount, missingCount);
        }
      });
    });
  }

  checkVerificationCompletion(checked: number, total: number, exists: number, missing: number): void {
    if (checked === total) {
      this.loading = false;
      if (missing > 0) {
        if (confirm(`Vérification terminée:\n✓ ${exists} compte(s) GitLab trouvé(s)\n✗ ${missing} compte(s) manquant(s)\n\nVoulez-vous créer automatiquement les comptes manquants sur GitLab ?`)) {
          this.createMissingGitLabAccounts();
        }
      } else {
        alert(`Vérification terminée:\n✓ ${exists} compte(s) GitLab trouvé(s)\n✗ ${missing} compte(s) manquant(s)`);
      }
    }
  }

  createMissingGitLabAccounts(): void {
    const token = localStorage.getItem('gitlabToken');
    if (!token) {
      alert("Erreur: Token GitLab non trouvé. Veuillez configurer votre token dans votre profil (http://localhost:4200/profile).");
      return;
    }

    this.loading = true;
    const missingStudents = this.students.filter(s => s.gitlabUsername && s.gitlabAccountExists === false);
    let createdCount = 0;
    let errorCount = 0;
    let processedCount = 0;
    let errorMessages: string[] = [];

    missingStudents.forEach(student => {
      // Create user object for GitLab API
      const newUser = {
        name: `${student.firstName} ${student.lastName}`,
        username: student.gitlabUsername,
        email: student.email,
        password: 'PanelStudent2024!', // Stronger default password
        skip_confirmation: true
      };

      this.gitlabApiService.createUser(newUser).subscribe({
        next: (user) => {
          console.log(`Created GitLab user for ${student.username}`);
          student.gitlabAccountExists = true;
          createdCount++;
          processedCount++;
          this.checkCreationCompletion(processedCount, missingStudents.length, createdCount, errorCount, errorMessages);
        },
        error: (err) => {
          console.error(`Failed to create GitLab user for ${student.username}`, err);
          errorCount++;
          processedCount++;
          // Try to extract meaningful error message
          let msg = err.error?.message || err.message || 'Unknown error';
          if (typeof msg === 'object') msg = JSON.stringify(msg);
          errorMessages.push(`${student.username}: ${msg}`);
          this.checkCreationCompletion(processedCount, missingStudents.length, createdCount, errorCount, errorMessages);
        }
      });
    });
  }

  checkCreationCompletion(processed: number, total: number, created: number, errors: number, errorMessages: string[] = []): void {
    if (processed === total) {
      this.loading = false;
      let message = `Création terminée:\n✓ ${created} compte(s) créé(s)\n✗ ${errors} erreur(s)`;
      if (errors > 0 && errorMessages.length > 0) {
        message += `\n\nDétails des erreurs:\n` + errorMessages.join('\n');
      } else {
        message += `\n\nMot de passe par défaut: PanelStudent2024!`;
      }
      alert(message);
    }
  }


}
