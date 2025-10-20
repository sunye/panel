import { Routes } from '@angular/router';
import { AskApiComponent } from './ask-api/ask-api.component';
import { HomeComponent } from './home/home.component';
import { ProjectComponent } from './project/project.component';
import { UserLoginComponent } from './user-login/user-login.component';
import { CreateAccountComponent } from './create-account/create-account.component';
import { ResetPasswordComponent } from './reset-password/reset-password.component';
import { ProjectMonitoringComponent } from './project-monitoring/project-monitoring.component';
import { TeachingUnitComponent } from './teaching-unit/teaching-unit.component';
import { LabEvaluationComponent } from './lab-evaluation/lab-evaluation.component';

import { authGuard } from './authGard/auth.guard';
import { ForbiddenComponent } from './forbidden/forbidden.component';
import { AdminComponent } from './admin/admin.component';
import { TeachingUnitsManagementComponent } from './teaching-units-management/teaching-units-management.component';

export const routes: Routes = [
  {
    path: 'home',
    component: HomeComponent,
    canActivate: [authGuard],
    data: { roles: ['TEACHER', 'STUDENT', 'ADMIN'] },
  },
  {
    path: 'ask-api',
    component: AskApiComponent,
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
    path: 'app-teaching-units-management',
    component: TeachingUnitsManagementComponent,
    canActivate: [authGuard],
    data: { roles: ['TEACHER', 'ADMIN', 'STUDENT'] },
  },
  { path: 'login', component: UserLoginComponent },
  { path: 'create', component: CreateAccountComponent },
  { path: 'resetPassword', component: ResetPasswordComponent },
  { path: 'forbidden', component: ForbiddenComponent },
  {
    path: 'admin',
    component: AdminComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  },
  {
    path: 'project-monitoring',
    component: ProjectMonitoringComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  }, // Route dynamique
  {
    path: 'teaching-unit',
    component: TeachingUnitComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  }, // Route dynamique
  {
    path: 'lab-evaluation',
    component: LabEvaluationComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  }, // Route dynamique
  { path: '', redirectTo: '/home', pathMatch: 'full' }, // Redirection vers home de base
  { path: '**', redirectTo: '/home' }, // Optionnel : redirection des chemins inconnus
];
