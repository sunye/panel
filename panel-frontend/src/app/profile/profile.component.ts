import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UserProfileService, GitLabConfig } from '../services/user-profile.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit {
  username: string = '';
  gitlabUsername: string = '';
  gitlabToken: string = '';
  hasExistingToken: boolean = false;

  loading: boolean = false;
  saveSuccess: boolean = false;
  saveError: string = '';

  constructor(
    private userProfileService: UserProfileService
  ) { }

  ngOnInit(): void {
    // Get the current username from localStorage
    this.username = localStorage.getItem('username') || '';
    console.log('Username from localStorage:', this.username);

    if (this.username) {
      this.loadGitLabConfig();
    } else {
      console.error('No username found in localStorage. Please login first.');
      this.saveError = 'Veuillez vous connecter d\'abord';
    }
  }

  loadGitLabConfig(): void {
    this.loading = true;
    this.userProfileService.getGitLabConfig(this.username).subscribe({
      next: (config: GitLabConfig) => {
        this.gitlabUsername = config.gitlabUsername || '';
        this.hasExistingToken = config.hasToken === 'true';
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading GitLab config:', err);
        this.loading = false;
      }
    });
  }

  saveGitLabToken(): void {
    if (!this.gitlabUsername || !this.gitlabToken) {
      this.saveError = 'Veuillez remplir tous les champs';
      return;
    }

    this.loading = true;
    this.saveSuccess = false;
    this.saveError = '';

    this.userProfileService.updateGitLabToken(this.username, this.gitlabToken, this.gitlabUsername).subscribe({
      next: () => {
        this.saveSuccess = true;
        this.hasExistingToken = true;

        // Save to localStorage so GitlabApiService can use it
        localStorage.setItem('gitlabToken', this.gitlabToken);

        this.gitlabToken = ''; // Clear the token field for security
        this.loading = false;

        // Clear success message after 3 seconds
        setTimeout(() => {
          this.saveSuccess = false;
        }, 3000);
      },
      error: (err) => {
        console.error('Error saving GitLab token:', err);
        this.saveError = 'Erreur lors de l\'enregistrement du token';
        this.loading = false;
      }
    });
  }

  get tokenStatus(): string {
    if (this.hasExistingToken) {
      return 'Token configuré ✓';
    }
    return 'Aucun token configuré';
  }
}
