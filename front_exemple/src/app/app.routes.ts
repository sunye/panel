import { Routes } from '@angular/router';
import { AskApiComponent } from './ask-api/ask-api.component';
import { AppComponent } from './app.component';

export const routes: Routes = [
    {path:'', component: AppComponent},
    {path:'ask-api', component: AskApiComponent},
];
