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

export const routes: Routes = [
    {path: '', redirectTo: '/login', pathMatch: 'full' }, // Redirection vers login de base
    {path:'home', component: HomeComponent, canActivate: [authGuard]},
    {path:'ask-api', component: AskApiComponent, canActivate: [authGuard]},
    {path:'project', component: ProjectComponent, canActivate: [authGuard]},
    {path:'login', component: UserLoginComponent},
    {path: 'create', component: CreateAccountComponent },
    {path: 'resetPassword', component: ResetPasswordComponent },
    {path: 'project-monitoring/:id', component: ProjectMonitoringComponent }, // Route dynamique
    {path: 'teaching-unit/:id', component: TeachingUnitComponent }, // Route dynamique
    {path: 'lab-evaluation/:id', component: LabEvaluationComponent }, // Route dynamique
    {path: '**', redirectTo: '/home' } // Optionnel : redirection des chemins inconnus
];
