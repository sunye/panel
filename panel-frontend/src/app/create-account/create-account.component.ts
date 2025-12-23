import { Component } from '@angular/core';
import { AbstractControl, FormControl, FormGroup, FormsModule, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { User } from '../User';
import { LoginServiceService } from '../services/login-service.service';
import { CommonModule, NgIf } from '@angular/common';
import { AppComponent } from '../app.component';

@Component({
  selector: 'app-create-account',
  templateUrl: './create-account.component.html',
  styleUrl: './create-account.component.css',
  standalone: true,
  imports: [
    FormsModule, 
    RouterLink,
    NgIf,
    ReactiveFormsModule,
    CommonModule
  ]
})
export class CreateAccountComponent {

  constructor(private route: Router, private authService: LoginServiceService, public appComponent: AppComponent){}

  // user: User = new User();
  msg: string = '';
  successMessage: string = '';
  user: any = {
    username: '',
    firstname: '',
    lastname: '',
    password: '',
    token:''
  };
  
  mdpConfirmation: string = '';
  submitted = false;

  public onSubmit(){
    console.log(this.profileForm.value.confirmPassword)
      this.submitted = true;
      this.user.password = ''+this.profileForm.value.password;
      this.user.username = ''+this.profileForm.value.username;
      this.user.token = ''+this.profileForm.value.token;

      this.authService.register(this.user).subscribe(
        (data: any) => {
          this.successMessage = 'Compte créé avec succès'
          this.resetForm()
        },
        error => {
          console.error(error);
          this.successMessage = ''
          // Gestion des erreurs en fonction des codes HTTP
          if (error.status === 409) {
            this.msg = "Cet utilisateur existe déjà, veuillez choisir un autre nom d'utilisateur";
          } else {
            this.msg = "Une erreur inattendue s'est produite.";
          }
        }
      );
  }


  resetForm() {
    this.profileForm.reset()
    this.msg = '';
    this.user = new User();
    this.mdpConfirmation = '';
  }





  static MatchValidator(source: string, target: string): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const sourceCtrl = control.get(source);
      const targetCtrl = control.get(target);

      return sourceCtrl && targetCtrl && sourceCtrl.value !== targetCtrl.value
        ? { mismatch: true }
        : null;
    };
  }

  profileForm = new FormGroup(
    {
      password: new FormControl('', [Validators.required]),
      confirmPassword: new FormControl('', [Validators.required]),
      username: new FormControl('', [Validators.required]),
      firstname: new FormControl('', [Validators.required]),
      lastname: new FormControl('', [Validators.required]),
      token: new FormControl('', [Validators.required])

    },
    [CreateAccountComponent.MatchValidator('password', 'confirmPassword')]
  );

  get passwordMatchError() {
    return (
      this.profileForm.getError('mismatch') &&
      this.profileForm.get('confirmPassword')?.touched
    );
  }

  

}
