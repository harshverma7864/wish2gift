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
          <button class="btn btn-outline">Change Photo</button>
        </div>

        <form (ngSubmit)="saveProfile()" class="profile-form">
          <div class="form-row">
            <div class="form-group">
              <label>First Name</label>
              <input type="text" [(ngModel)]="profile.firstName" name="firstName" required>
            </div>
            <div class="form-group">
              <label>Last Name</label>
              <input type="text" [(ngModel)]="profile.lastName" name="lastName" required>
            </div>
          </div>

          <div class="form-group">
            <label>Email</label>
            <input type="email" [(ngModel)]="profile.email" name="email" disabled>
            <small>Email cannot be changed</small>
          </div>

          <div class="form-group">
            <label>Phone Number</label>
            <input type="tel" [(ngModel)]="profile.phone" name="phone" placeholder="+91 9876543210">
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

      <div class="danger-zone">
        <h3>⚠️ Danger Zone</h3>
        <p>Once you delete your account, there is no going back. Please be certain.</p>
        <button class="btn btn-danger">Delete Account</button>
      </div>
    </div>
  `,
  styles: [`
    .profile-container {
      max-width: 800px;
      margin: 0 auto;
      padding: 2rem;
    }

    .profile-header {
      margin-bottom: 2rem;
    }

    .back-link {
      color: #667eea;
      text-decoration: none;
      font-size: 0.9rem;
      display: inline-block;
      margin-bottom: 1rem;
    }

    .back-link:hover {
      text-decoration: underline;
    }

    .profile-header h1 {
      color: #333;
      margin: 0 0 0.5rem 0;
    }

    .profile-header p {
      color: #666;
      margin: 0;
    }

    .profile-card {
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      padding: 2rem;
      margin-bottom: 2rem;
    }

    .avatar-section {
      display: flex;
      flex-direction: column;
      align-items: center;
      margin-bottom: 2rem;
      padding-bottom: 2rem;
      border-bottom: 1px solid #eee;
    }

    .avatar {
      width: 100px;
      height: 100px;
      border-radius: 50%;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-size: 2rem;
      font-weight: 600;
      margin-bottom: 1rem;
    }

    .profile-form {
      display: flex;
      flex-direction: column;
      gap: 1.5rem;
    }

    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 1rem;
    }

    .form-group {
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
    }

    .form-group label {
      font-weight: 500;
      color: #333;
    }

    .form-group input,
    .form-group textarea {
      padding: 0.75rem 1rem;
      border: 1px solid #ddd;
      border-radius: 8px;
      font-size: 1rem;
      transition: border-color 0.3s;
    }

    .form-group input:focus,
    .form-group textarea:focus {
      outline: none;
      border-color: #667eea;
    }

    .form-group input:disabled {
      background: #f5f5f5;
      color: #888;
    }

    .form-group small {
      color: #888;
      font-size: 0.8rem;
    }

    .form-actions {
      display: flex;
      gap: 1rem;
      justify-content: flex-end;
      margin-top: 1rem;
    }

    .btn {
      padding: 0.75rem 1.5rem;
      border-radius: 8px;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
      border: none;
      text-decoration: none;
      display: inline-block;
    }

    .btn-primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .btn-primary:hover:not(:disabled) {
      transform: translateY(-2px);
      box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
    }

    .btn-primary:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }

    .btn-outline {
      background: transparent;
      border: 1px solid #ddd;
      color: #333;
    }

    .btn-outline:hover {
      border-color: #667eea;
      color: #667eea;
    }

    .btn-danger {
      background: #dc3545;
      color: white;
    }

    .btn-danger:hover {
      background: #c82333;
    }

    .message {
      padding: 1rem;
      border-radius: 8px;
      text-align: center;
    }

    .message.success {
      background: #d4edda;
      color: #155724;
    }

    .message.error {
      background: #f8d7da;
      color: #721c24;
    }

    .danger-zone {
      background: #fff5f5;
      border: 1px solid #fed7d7;
      border-radius: 12px;
      padding: 1.5rem;
    }

    .danger-zone h3 {
      color: #c53030;
      margin: 0 0 0.5rem 0;
    }

    .danger-zone p {
      color: #666;
      margin: 0 0 1rem 0;
    }

    @media (max-width: 600px) {
      .form-row {
        grid-template-columns: 1fr;
      }
      
      .profile-container {
        padding: 1rem;
      }
    }
  `]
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
      next: () => {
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
