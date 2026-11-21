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
              pattern="[0-9]{10}"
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

          <div class="form-group">
            <label class="checkbox-label">
              <input 
                type="checkbox" 
                [(ngModel)]="acceptTerms"
                name="acceptTerms"
                required
              />
              {{ 'REGISTER.ACCEPT_TERMS' | translate }}
              <a href="#" target="_blank">{{ 'REGISTER.TERMS_LINK' | translate }}</a>
            </label>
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
            [disabled]="!registerForm.valid || loading || !acceptTerms || passwordMismatch"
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
  `,
  styles: [`
    .auth-container {
      min-height: calc(100vh - 140px);
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 2rem;
      background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    }

    .auth-card {
      background: white;
      padding: 2.5rem;
      border-radius: 16px;
      box-shadow: 0 10px 40px rgba(0,0,0,0.1);
      width: 100%;
      max-width: 500px;
    }

    .auth-header {
      text-align: center;
      margin-bottom: 2rem;
    }

    .auth-header h1 {
      color: #333;
      font-size: 1.75rem;
      margin-bottom: 0.5rem;
    }

    .auth-header p {
      color: #666;
    }

    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 1rem;
    }

    .form-group {
      margin-bottom: 1.25rem;
    }

    .form-group label {
      display: block;
      margin-bottom: 0.5rem;
      color: #333;
      font-weight: 500;
    }

    .form-control {
      width: 100%;
      padding: 0.875rem 1rem;
      border: 2px solid #e1e5eb;
      border-radius: 8px;
      font-size: 1rem;
      transition: border-color 0.3s ease;
      box-sizing: border-box;
    }

    .form-control:focus {
      outline: none;
      border-color: #667eea;
    }

    .hint {
      display: block;
      margin-top: 0.25rem;
      color: #888;
      font-size: 0.85rem;
    }

    .checkbox-label {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      color: #666;
      cursor: pointer;
      flex-wrap: wrap;
    }

    .checkbox-label a {
      color: #667eea;
      text-decoration: none;
    }

    .checkbox-label a:hover {
      text-decoration: underline;
    }

    .error-message {
      background: #fee;
      color: #c00;
      padding: 0.75rem;
      border-radius: 8px;
      margin-bottom: 1rem;
      text-align: center;
    }

    .btn {
      display: block;
      width: 100%;
      padding: 1rem;
      border: none;
      border-radius: 8px;
      font-size: 1rem;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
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

    .auth-footer {
      text-align: center;
      margin-top: 1.5rem;
      padding-top: 1.5rem;
      border-top: 1px solid #eee;
    }

    .auth-footer p {
      color: #666;
    }

    .auth-footer a {
      color: #667eea;
      text-decoration: none;
      font-weight: 600;
    }

    .auth-footer a:hover {
      text-decoration: underline;
    }

    @media (max-width: 480px) {
      .form-row {
        grid-template-columns: 1fr;
      }
    }
  `]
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
  acceptTerms = false;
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
    if (this.passwordMismatch || !this.acceptTerms) {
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
        console.log('Register success response:', response);
        if (response && response.success) {
          this.router.navigate(['/dashboard']);
        } else {
          this.error = response?.message || 'Registration failed';
          this.loading = false;
        }
      },
      error: (err) => {
        console.error('Register error:', err);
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
