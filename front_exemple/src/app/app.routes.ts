import { Routes } from '@angular/router';
import { AskApiComponent } from './ask-api/ask-api.component';
import { AppComponent } from './app.component';
import { HomeComponent } from './home/home.component';
import { ProjectComponent } from './project/project.component';
import { UserLoginComponent } from './user-login/user-login.component';
import { CreateAccountComponent } from './create-account/create-account.component';
import { ResetPasswordComponent } from './reset-password/reset-password.component';
import { authGuard } from './authGard/auth.guard';
import { ForbiddenComponent } from './forbidden/forbidden.component';
import { AdminComponent } from './admin/admin.component';

export const routes: Routes = [
    {path:'home', component: HomeComponent, canActivate: [authGuard], data: {roles: ['TEACHER', 'STUDENT', 'ADMIN']}},
    {path:'ask-api', component: AskApiComponent, canActivate: [authGuard], data: {roles: ['TEACHER', 'ADMIN']}},
    {path:'project', component: ProjectComponent, canActivate: [authGuard], data: {roles: ['TEACHER', 'ADMIN']}},
    {path:'login', component: UserLoginComponent},
    {path: 'create', component: CreateAccountComponent },
    {path: 'resetPassword', component: ResetPasswordComponent },
    {path: 'forbidden', component: ForbiddenComponent},
    {path: 'admin', component: AdminComponent, canActivate: [authGuard], data: {roles: ['ADMIN']}},
];
