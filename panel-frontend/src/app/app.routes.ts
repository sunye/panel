import { Routes } from '@angular/router';
import { AskApiComponent } from './ask-api/ask-api.component';
import { HomeComponent } from './home/home.component';
import { ProjectComponent } from './project/project.component';
import { UserLoginComponent } from './user-login/user-login.component';
import { CreateAccountComponent } from './create-account/create-account.component';
import { RegisterComponent } from './register/register.component';
import { ResetPasswordComponent } from './reset-password/reset-password.component';
import { ProjectMonitoringComponent } from './project-monitoring/project-monitoring.component';
import { TeachingUnitComponent } from './teaching-unit/teaching-unit.component';
import { LabEvaluationComponent } from './lab-evaluation/lab-evaluation.component';
import { CreateProjectComponent } from './create-project/create-project.component';
import { ProfileComponent } from './profile/profile.component';

import { authGuard } from './authGard/auth.guard';
import { ForbiddenComponent } from './forbidden/forbidden.component';
import { AdminComponent } from './admin/admin.component';
import { TeachingUnitsManagementComponent } from './teaching-units-management/teaching-units-management.component';

export const routes: Routes = [
  // Routes publiques
  { path: 'login', component: UserLoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'create', component: CreateAccountComponent },
  { path: 'resetPassword', component: ResetPasswordComponent },
  { path: 'forbidden', component: ForbiddenComponent },

  // Routes protégées - Accueil
  {
    path: 'home',
    component: HomeComponent,
    canActivate: [authGuard],
    data: { roles: ['TEACHER', 'STUDENT', 'ADMIN'] },
  },

  // Routes protégées - Unités d'Enseignement
  {
    path: 'app-teaching-units-management',
    component: TeachingUnitsManagementComponent,
    canActivate: [authGuard],
    data: { roles: ['TEACHER', 'ADMIN', 'STUDENT'] },
  },
  {
    path: 'teaching-unit',
    component: TeachingUnitComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  },

  // Routes protégées - Projets (TEACHER/ADMIN uniquement)
  {
    path: 'create-project',
    component: CreateProjectComponent,
    canActivate: [authGuard],
    data: { roles: ['TEACHER', 'ADMIN'] },
  },
  {
    path: 'project',
    component: ProjectComponent,
    canActivate: [authGuard],
    data: { roles: ['TEACHER', 'ADMIN'] },
  },
  {
    path: 'project-monitoring',
    component: ProjectMonitoringComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  },
  {
    path: 'lab-evaluation',
    component: LabEvaluationComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  },

  // Routes protégées - Configuration
  {
    path: 'profile',
    component: ProfileComponent,
    canActivate: [authGuard],
    data: { roles: ['TEACHER', 'ADMIN'] },
  },
  {
    path: 'admin',
    component: AdminComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  },

  // Routes obsolètes (à supprimer plus tard)
  {
    path: 'ask-api',
    component: AskApiComponent,
    canActivate: [authGuard],
    data: { roles: ['TEACHER', 'ADMIN'] },
  },

  // Redirections
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: '**', redirectTo: '/home' },
];
