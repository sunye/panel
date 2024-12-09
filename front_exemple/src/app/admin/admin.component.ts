import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { LoginServiceService } from '../services/login-service.service';
import { AdminServiceService } from '../services/admin-service.service';
import { User } from '../User';
import { FormsModule } from '@angular/forms';
import { NgFor, NgIf } from '@angular/common';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [
    FormsModule,
    NgIf,
    NgFor
  ],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.css'
})
export class AdminComponent {

  constructor(public router: Router, public userService: LoginServiceService, public adminService: AdminServiceService) { }

  username: string = '';
  user: User = new User();
  userExists: boolean = false;
  roles: string[] = [];
  rolesExistant: string[] = ['ADMIN', 'TEACHER', 'STUDENT'];
  selectedRoles = new Set<string>();
  userSend: any = {
    username: '',
    roles: []
  }
  successMessage: string = '';

  userChange: any = {
    username: '',
    password: '',
    token:''
  };
  passwordConfirmation: string = '';

  checkUserByUsername() {
    this.userExists = false;
    if(this.user.username) {
      this.selectedRoles.clear();
      this.roles = [];
      console.log('User:', this.user);
      this.userService.getUser(this.user.username).subscribe(
        (data: any) => {
          console.log(data);
          this.userExists = true;
          for(let role of data.roles) {
            this.roles.push(role['role']);
          }
          console.log('Roles:', this.roles);
        },
        error => {
          console.log("Erreur lors de la récupération de l'utilisateur");
          console.log(error);
        }
      );
    }
  }

  updateRoles() {
    const updatedRoles = Array.from(this.selectedRoles);
    this.userSend.username = this.user.username;
    this.userSend.roles = updatedRoles;
    console.log('UserSend:', this.userSend);
    
    this.adminService.updateUsersRoles(this.userSend).subscribe(
      (data: any) => {
        console.log(data);
        this.checkUserByUsername();
        this.successMessage = 'Rôles mis à jour avec succès';
      },
      error => {
        console.log(error);
      }
    );
  }

  onRoleChange(event: Event, role: string) {
    const checkbox = event.target as HTMLInputElement;
    for (let r of this.roles) {
      this.selectedRoles.add(r);
    }
    if (checkbox.checked) {
        this.selectedRoles.add(role); // Ajouter le rôle si coché
    } else {
        this.selectedRoles.delete(role); // Supprimer le rôle si décoché
    }
    console.log(this.selectedRoles); // Afficher les rôles sélectionnés
}

  matchRole(role: string): boolean {
    for(let r of this.roles) {
      if(r === role) {
        return true;
      }
    }
    return false;
  }

  //For changing the password of the user

  submitted = false;
  msg = '';
  researchUser(username: string){
    this.userService.getUser(username).subscribe(
      (data) => {
        console.log(data)
        if(data !== null){
          this.submitted = true;
          this.user.username = username;
          this.msg=''
        }
        else{
          this.msg = 'Veuillez vérifier le nom d\'utilisateur saisi cet utilisateur n\'exite pas'
        }
      }
    )
  }

  arePasswordsMatching(): boolean {
    return this.userChange.password.length > 1 && this.user.password === this.passwordConfirmation;
  }

  onSubmit(){
  }

}
