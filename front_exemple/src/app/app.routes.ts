import { Routes } from '@angular/router';
import { AskApiComponent } from './ask-api/ask-api.component';
import { HomeComponent } from './home/home.component';
import { UploadFileComponent } from './upload-file/upload-file.component';
import { UserLoginComponent } from './user-login/user-login.component';

export const routes: Routes = [
    {path:'home', component: HomeComponent},
    {path:'ask-api', component: AskApiComponent},
    {path: 'upload-file', component: UploadFileComponent},
    {path:'login', component: UserLoginComponent},
];
