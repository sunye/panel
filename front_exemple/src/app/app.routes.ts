import { Routes } from '@angular/router';
import { AskApiComponent } from './ask-api/ask-api.component';
import { AppComponent } from './app.component';
import { HomeComponent } from './home/home.component';
import { ProjectComponent } from './project/project.component';

export const routes: Routes = [
    {path:'home', component: HomeComponent},
    {path:'ask-api', component: AskApiComponent},
    {path:'project', component: ProjectComponent},
];
