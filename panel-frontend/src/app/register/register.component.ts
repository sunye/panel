import { Component } from '@angular/core';
import { CommonModule, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LoginServiceService } from '../services/login-service.service';

@Component({
    selector: 'app-register',
    standalone: true,
    imports: [FormsModule, RouterLink, NgIf, CommonModule],
    templateUrl: './register.component.html',
    styleUrl: './register.component.css',
})
export class RegisterComponent {
    constructor(
        public router: Router,
        public loginService: LoginServiceService
    ) { }

    // User credentials
    user: any = {
        username: '',
        firstname: '',
        lastname: '',
        password: '',
    };

    confirmPassword: string = '';
    selectedRole: 'STUDENT' | 'TEACHER' = 'STUDENT';

    // Messages
    successMsg: string = '';
    errorMsg: string = '';
    loading: boolean = false;

    onSubmit() {
        // Reset messages
        this.successMsg = '';
        this.errorMsg = '';

        // Validate passwords match
        if (this.user.password !== this.confirmPassword) {
            this.errorMsg = 'Les mots de passe ne correspondent pas';
            return;
        }

        // Validate all fields are filled
        if (!this.user.username || !this.user.firstname || !this.user.lastname || !this.user.password) {
            this.errorMsg = 'Veuillez remplir tous les champs';
            return;
        }

        this.loading = true;

        // Choose the appropriate endpoint based on role
        const endpoint = this.selectedRole === 'STUDENT'
            ? this.loginService.registerStudent(this.user)
            : this.loginService.registerTeacher(this.user);

        endpoint.subscribe(
            (response: any) => {
                console.log('Registration successful:', response);
                this.successMsg = `Compte ${this.selectedRole === 'STUDENT' ? 'étudiant' : 'enseignant'} créé avec succès ! Redirection vers la page de connexion...`;
                this.loading = false;

                // Redirect to login after 2 seconds
                setTimeout(() => {
                    this.router.navigate(['/login']);
                }, 2000);
            },
            (error) => {
                console.error('Registration error:', error);
                this.loading = false;

                switch (error.status) {
                    case 409:
                        this.errorMsg = 'Ce nom d\'utilisateur existe déjà';
                        break;
                    case 400:
                        this.errorMsg = 'Données invalides. Veuillez vérifier vos informations';
                        break;
                    default:
                        this.errorMsg = `Erreur lors de la création du compte: ${error.message || 'Erreur inconnue'}`;
                        break;
                }
            }
        );
    }

    // Toggle between student and teacher roles
    selectRole(role: 'STUDENT' | 'TEACHER') {
        this.selectedRole = role;
        this.errorMsg = '';
        this.successMsg = '';
    }
}
