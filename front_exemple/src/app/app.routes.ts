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

export const routes: Routes = [
    {path:'home', component: HomeComponent, canActivate: [authGuard], data: {roles: ['TEACHER', 'STUDENT']}},
    {path:'ask-api', component: AskApiComponent, canActivate: [authGuard], data: {roles: ['TEACHER']}},
    {path:'project', component: ProjectComponent, canActivate: [authGuard], data: {roles: ['TEACHER']}},
    {path:'login', component: UserLoginComponent},
    {path: 'create', component: CreateAccountComponent },
    {path: 'resetPassword', component: ResetPasswordComponent },
    {path: 'forbidden', component: ForbiddenComponent}
];
