import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, TranslateModule],
  template: `
    <div class="auth-container">
      <div class="auth-card">
        <div class="auth-header">
          <h1>{{ 'REGISTER.TITLE' | translate }}</h1>
          <p>{{ 'REGISTER.SUBTITLE' | translate }}</p>
        </div>

        <form (ngSubmit)="onSubmit()" #registerForm="ngForm">
          <div class="form-row">
            <div class="form-group">
              <label for="firstName">{{ 'REGISTER.FIRST_NAME' | translate }}</label>
              <input 
                type="text" 
                id="firstName" 
                name="firstName"
                [(ngModel)]="user.firstName"
                required
                placeholder="{{ 'REGISTER.FIRST_NAME_PLACEHOLDER' | translate }}"
                class="form-control"
              />
            </div>

            <div class="form-group">
              <label for="lastName">{{ 'REGISTER.LAST_NAME' | translate }}</label>
              <input 
                type="text" 
                id="lastName"
                name="lastName"
                [(ngModel)]="user.lastName"
                required
                placeholder="{{ 'REGISTER.LAST_NAME_PLACEHOLDER' | translate }}"
                class="form-control"
              />
            </div>
          </div>

          <div class="form-group">
            <label for="email">{{ 'REGISTER.EMAIL' | translate }}</label>
            <input 
              type="email" 
              id="email" 
              name="email"
              [(ngModel)]="user.email"
              required
              email
              placeholder="{{ 'REGISTER.EMAIL_PLACEHOLDER' | translate }}"
              class="form-control"
            />
          </div>

          <div class="form-group">
            <label for="phone">{{ 'REGISTER.PHONE' | translate }}</label>
            <input 
              type="tel" 
              id="phone"
              name="phone"
              [(ngModel)]="user.phone"
              required
              pattern="[6-9][0-9]{9}"
              placeholder="{{ 'REGISTER.PHONE_PLACEHOLDER' | translate }}"
              class="form-control"
            />
          </div>

          <div class="form-group">
            <label for="password">{{ 'REGISTER.PASSWORD' | translate }}</label>
            <input 
              type="password" 
              id="password"
              name="password"
              [(ngModel)]="user.password"
              required
              minlength="8"
              maxlength="72"
              pattern="(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,72}"
              placeholder="{{ 'REGISTER.PASSWORD_PLACEHOLDER' | translate }}"
              class="form-control"
            />
            <small class="hint">Min 8 chars with uppercase, lowercase, number &amp; special character</small>
          </div>

          <div class="form-group">
            <label for="confirmPassword">{{ 'REGISTER.CONFIRM_PASSWORD' | translate }}</label>
            <input 
              type="password" 
              id="confirmPassword"
              name="confirmPassword"
              [(ngModel)]="confirmPassword"
              required
              placeholder="{{ 'REGISTER.CONFIRM_PASSWORD_PLACEHOLDER' | translate }}"
              class="form-control"
            />
          </div>

          <div *ngIf="error" class="error-message">
            {{ error }}
          </div>

          <div *ngIf="passwordMismatch" class="error-message">
            {{ 'REGISTER.PASSWORD_MISMATCH' | translate }}
          </div>

          <button 
            type="submit" 
            class="btn btn-primary btn-block"
            [disabled]="!registerForm.valid || loading || passwordMismatch"
          >
            <span *ngIf="!loading">{{ 'REGISTER.SUBMIT' | translate }}</span>
            <span *ngIf="loading">{{ 'REGISTER.LOADING' | translate }}</span>
          </button>
        </form>

        <div class="auth-footer">
          <p>
            {{ 'REGISTER.HAS_ACCOUNT' | translate }}
            <a routerLink="/login">{{ 'REGISTER.LOGIN_LINK' | translate }}</a>
          </p>
        </div>
      </div>
    </div>
  `
})
export class RegisterComponent {
  user = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    password: ''
  };
  confirmPassword = '';
  loading = false;
  error = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  get passwordMismatch(): boolean {
    return this.confirmPassword.length > 0 && this.user.password !== this.confirmPassword;
  }

  onSubmit(): void {
    if (this.passwordMismatch) {
      return;
    }

    this.loading = true;
    this.error = '';

    this.authService.register(
      this.user.firstName,
      this.user.lastName,
      this.user.email,
      this.user.password,
      this.user.phone
    ).subscribe({
      next: (response) => {
        if (response && response.success) {
          this.router.navigate(['/dashboard']);
        } else {
          this.error = response?.message || 'Registration failed';
          this.loading = false;
        }
      },
      error: (err) => {
        // Handle different error response structures
        if (err.error?.message) {
          this.error = err.error.message;
        } else if (err.error?.error?.message) {
          this.error = err.error.error.message;
        } else if (typeof err.error === 'string') {
          this.error = err.error;
        } else {
          this.error = 'Registration failed. Please try again.';
        }
        this.loading = false;
      }
    });
  }
}
