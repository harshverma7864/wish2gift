import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { AuthService } from '../../core/services/auth.service';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, TranslateModule],
  template: `
    <div class="profile-container">
      <div class="profile-header">
        <a routerLink="/dashboard" class="back-link">← Back to Dashboard</a>
        <h1>👤 Edit Profile</h1>
        <p>Update your personal information</p>
      </div>

      <div class="profile-card">
        <div class="avatar-section">
          <div class="avatar">
            {{ getInitials() }}
          </div>
        </div>

        <form (ngSubmit)="saveProfile()" class="profile-form">
          <div class="form-row">
            <div class="form-group">
              <label>First Name</label>
              <input type="text" [(ngModel)]="profile.firstName" name="firstName" required maxlength="50">
            </div>
            <div class="form-group">
              <label>Last Name</label>
              <input type="text" [(ngModel)]="profile.lastName" name="lastName" maxlength="50">
            </div>
          </div>

          <div class="form-group">
            <label>Email</label>
            <input type="email" [(ngModel)]="profile.email" name="email" disabled>
            <small>Email cannot be changed</small>
          </div>

          <div class="form-group">
            <label>Phone Number</label>
            <input type="tel" [(ngModel)]="profile.phone" name="phone" maxlength="15" placeholder="9876543210">
          </div>

          <div class="form-group">
            <label>Date of Birth</label>
            <input type="date" [(ngModel)]="profile.dateOfBirth" name="dateOfBirth">
          </div>

          <div class="form-group">
            <label>Address</label>
            <textarea [(ngModel)]="profile.address" name="address" rows="3" placeholder="Enter your address"></textarea>
          </div>

          <div class="form-actions">
            <button type="button" class="btn btn-outline" routerLink="/dashboard">Cancel</button>
            <button type="submit" class="btn btn-primary" [disabled]="saving">
              {{ saving ? 'Saving...' : 'Save Changes' }}
            </button>
          </div>

          <div *ngIf="message" class="message" [class.success]="!isError" [class.error]="isError">
            {{ message }}
          </div>
        </form>
      </div>
    </div>
  `
})
export class ProfileComponent implements OnInit {
  profile = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    dateOfBirth: '',
    address: ''
  };
  saving = false;
  message = '';
  isError = false;

  constructor(
    private authService: AuthService,
    private apiService: ApiService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (user) {
      this.profile.firstName = user.firstName || '';
      this.profile.lastName = user.lastName || '';
      this.profile.email = user.email || '';
    }
    this.apiService.getProfile().subscribe({
      next: (response) => {
        for (const key of Object.keys(this.profile) as (keyof typeof this.profile)[]) {
          this.profile[key] = response.data[key] || '';
        }
      }
    });
  }

  getInitials(): string {
    const first = this.profile.firstName?.charAt(0) || '';
    const last = this.profile.lastName?.charAt(0) || '';
    return (first + last).toUpperCase() || 'U';
  }

  saveProfile(): void {
    this.saving = true;
    this.message = '';

    this.apiService.updateProfile(this.profile).subscribe({
      next: (response) => {
        this.authService.updateUser(response.data);
        this.message = 'Profile updated successfully!';
        this.isError = false;
        this.saving = false;
      },
      error: (err) => {
        this.message = err.error?.message || 'Failed to update profile';
        this.isError = true;
        this.saving = false;
      }
    });
  }
}
