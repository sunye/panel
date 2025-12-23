import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { LoginServiceService } from '../services/login-service.service';
import { AdminServiceService } from '../services/admin-service.service';
import { User } from '../User';
import { FormsModule } from '@angular/forms';
import { CommonModule, NgFor, NgIf } from '@angular/common';
import { AppComponent } from '../app.component';
import { CreateAccountComponent } from '../create-account/create-account.component';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [FormsModule, NgIf, NgFor, CommonModule, CreateAccountComponent],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.css',
})
export class AdminComponent {
  constructor(
    public router: Router,
    public userService: LoginServiceService,
    public adminService: AdminServiceService,
    public appComponent: AppComponent
  ) {}

  //For changing the roles of the user only for the admin
  username: string = '';
  user: User = new User();
  userExists: boolean = false;
  existingRoles: string[] = ['ADMIN', 'TEACHER', 'STUDENT'];
  selectedRoles = new Set<string>();
  userSend: any = {
    username: '',
    roles: [],
  };
  successMessage: string = '';

  //For changing the password of the user
  userChange: any = {
    username: '',
    password: '',
    token: '',
  };
  passwordConfirmation: string = '';
  passwordActual: string = '';
  submitted = false;
  msg = '';
  tokenMsg = '';
  errorOnUserSearch = false;
  errorOnUpdateRoles = false;
  token = '';

  ngOnInit(): void {
    this.userChange.username = localStorage.getItem('username');
    this.researchUser(this.userChange.username);
    this.token = localStorage.getItem('gitlabToken')!;
  }

  checkUserByUsername() {
    this.userExists = false;
    if (this.user.username) {
      this.selectedRoles.clear();
      this.selectedRoles = new Set<string>();
      console.log('User:', this.user);
      this.successMessage = '';
      this.userService.getUser(this.user.username).subscribe(
        (data: any) => {
          console.log(data);
          this.msg = '';
          this.userExists = true;
          for (let role of data.roles) {
            this.selectedRoles.add(role['role']);
          }
          console.log('Roles:', this.selectedRoles);
          //this.msg = ''
        },
        (error) => {
          console.log("Erreur lors de la récupération de l'utilisateur");
          console.log(error);
          this.errorOnUserSearch = true;
          switch (error.status) {
            case 404:
              this.msg = "Erreur : Nom d'utilisateur incorrect";
              break;
            default:
              this.msg = `Erreur : ${error.message}`;
              break;
          }
        }
      );
    }
  }

  updateRoles() {
    this.successMessage = '';
    const updatedRoles = Array.from(this.selectedRoles);
    this.userSend.username = this.user.username;
    this.userSend.roles = updatedRoles;
    console.log('UserSend:', this.userSend);

    this.adminService.updateUsersRoles(this.userSend).subscribe(
      (data: any) => {
        console.log(data);
        if (data.username === localStorage.getItem('username'))
          this.userService.setRoles(data.roles);
        this.successMessage = 'Rôles mis à jour avec succès';
      },
      (error) => {
        console.log(error);
        if (error.status === 404) {
          const errorDetails = error.error.details;

          switch (errorDetails) {
            case 'Role':
              this.msg = 'Erreur : Role incorrect';
              break;
            case 'User':
              this.msg = "Erreur : Nom d'utilisateur incorrect";
              break;
            default:
              this.msg = "Erreur : Détails de l'erreur indisponibles";
              break;
          }
        } else {
          this.msg = `Erreur inattendue : ${error.message}`;
        }
      }
    );
  }

  onRoleChange(event: Event) {
    console.log('Je passe E');
    const checkbox = event.target as HTMLInputElement;
    if (checkbox.checked) {
      // Ajouter le rôle s'il est coché
      this.selectedRoles.add(checkbox.value);
    } else {
      // Supprimer le rôle s'il est décoché
      this.selectedRoles.delete(checkbox.value);
    }
    console.log(Array.from(this.selectedRoles)); // Afficher les rôles sélectionnés
  }

  matchRole(role: string): boolean {
    for (let r of this.selectedRoles) {
      if (r === role) {
        return true;
      }
    }
    return false;
  }

  //For changing the password of the user

  researchUser(username: string) {
    this.userService.getUser(username).subscribe(
      (data: any) => {
        console.log(data);
        this.submitted = true;
        this.userChange.username = username;
        this.msg = '';
      },
      (error) => {
        console.log(error);
        this.msg =
          "Veuillez vérifier le nom d'utilisateur saisi si cet utilisateur n'exite pas";
      }
    );
  }

  arePasswordsMatching(): boolean {
    return (
      this.userChange.password.length > 1 &&
      this.userChange.password === this.passwordConfirmation
    );
  }

  areTokenRight(): boolean {
    return this.token.length > 1 && this.userChange.token !== this.token;
  }

  onSubmitChangePassword() {
    console.log('Value :', this.userChange);
    if (this.passwordConfirmation) {
      this.userService.resetUserPassword(this.userChange).subscribe(
        (data) => {
          console.log(data);
          this.userService.logout();
          this.router.navigate(['/login']);
        },
        (error) => {
          console.log(error);
          this.msg = 'Mot de passe non changé';
        }
      );
    }
  }

  onSubmitToken() {
    console.log('value :', this.userChange);
    this.tokenMsg = '';
    if (this.userChange.token) {
      console.log('Submit token');
      this.userService.updateToken(this.userChange).subscribe(
        (data) => {
          this.tokenMsg = 'Token mis à jour';
          this.token = this.userChange.token;
          this.userChange.token = '';
          localStorage.setItem('gitlabToken', this.token);
        },
        (error) => {
          console.log(error);
          this.tokenMsg = 'Token non mis à jour';
        }
      );
    }
  }
}
