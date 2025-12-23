import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { LoginServiceService } from '../services/login-service.service';
import { FormsModule, NgModel } from '@angular/forms';
import { User } from '../User';
import { CommonModule, NgIf } from '@angular/common';
import { AppComponent } from '../app.component';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  styleUrl: './reset-password.component.css',
  standalone: true,
  imports: [
    FormsModule, NgIf, CommonModule
  ]
})
export class ResetPasswordComponent {

  submitted = false;
  username ='';
  msg = '';
  // user : User = new User();
  user: any = {
    username: '',
    password: '',
    token:''
  };
  passwordConfirmation: string = '';

  constructor(private router: Router, private authService: LoginServiceService, public appComponent: AppComponent){}

  onSubmit(){
    console.log("value are here"); 
    this.authService.resetUserPassword(this.user).subscribe(
    data=>{
      console.log("response received")
      console.log(data)
      this.router.navigate(['/login'])
    })
  }

  researchUser(username: string){
    this.authService.getUser(username).subscribe(
      (data: any) => {
        this.submitted = true;
        this.user.username = username;
        this.msg=''
      },
      error => {
        switch (error.status) {
          case 404:
            this.msg = 'Erreur : Nom d\'utilisateur incorrect';
            break;
          default:
            this.msg = `Erreur : ${error.message}`;
            break;
        }
      }
    )
  }


  arePasswordsMatching(): boolean {
    return this.user.password.length > 1 && this.user.password === this.passwordConfirmation;
  }

}
