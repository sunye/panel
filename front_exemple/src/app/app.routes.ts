import { Routes } from '@angular/router';
import { AskApiComponent } from './ask-api/ask-api.component';
import { HomeComponent } from './home/home.component';
import { ProjectComponent } from './project/project.component';
import { UserLoginComponent } from './user-login/user-login.component';
import { CreateAccountComponent } from './create-account/create-account.component';
import { ResetPasswordComponent } from './reset-password/reset-password.component';

export const routes: Routes = [
    {path:'home', component: HomeComponent},
    {path:'ask-api', component: AskApiComponent},
    {path:'project', component: ProjectComponent},
    {path:'login', component: UserLoginComponent},
    {path: 'create', component: CreateAccountComponent },
    {path: 'resetPassword', component: ResetPasswordComponent },
];
