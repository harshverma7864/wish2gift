import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, TranslateModule],
  template: `
    <div class="auth-container">
      <div class="auth-card">
        <div class="auth-header">
          <h1>{{ 'LOGIN.TITLE' | translate }}</h1>
          <p>{{ 'LOGIN.SUBTITLE' | translate }}</p>
        </div>

        <form (ngSubmit)="onSubmit()" #loginForm="ngForm">
          <div class="form-group">
            <label for="email">{{ 'LOGIN.EMAIL' | translate }}</label>
            <input 
              type="email" 
              id="email" 
              name="email"
              [(ngModel)]="credentials.email"
              required
              email
              placeholder="{{ 'LOGIN.EMAIL_PLACEHOLDER' | translate }}"
              class="form-control"
            />
          </div>

          <div class="form-group">
            <label for="password">{{ 'LOGIN.PASSWORD' | translate }}</label>
            <input 
              type="password" 
              id="password"
              name="password"
              [(ngModel)]="credentials.password"
              required
              minlength="6"
              placeholder="{{ 'LOGIN.PASSWORD_PLACEHOLDER' | translate }}"
              class="form-control"
            />
          </div>

          <div class="form-options">
            <label class="checkbox-label">
              <input type="checkbox" [(ngModel)]="rememberMe" name="rememberMe" />
              {{ 'LOGIN.REMEMBER_ME' | translate }}
            </label>
            <a routerLink="/forgot-password" class="forgot-link">
              {{ 'LOGIN.FORGOT_PASSWORD' | translate }}
            </a>
          </div>

          <div *ngIf="error" class="error-message">
            {{ error }}
          </div>

          <button 
            type="submit" 
            class="btn btn-primary btn-block"
            [disabled]="!loginForm.valid || loading"
          >
            <span *ngIf="!loading">{{ 'LOGIN.SUBMIT' | translate }}</span>
            <span *ngIf="loading">{{ 'LOGIN.LOADING' | translate }}</span>
          </button>
        </form>

        <div class="auth-footer">
          <p>
            {{ 'LOGIN.NO_ACCOUNT' | translate }}
            <a routerLink="/register">{{ 'LOGIN.REGISTER_LINK' | translate }}</a>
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
      max-width: 420px;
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

    .form-options {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 1.5rem;
    }

    .checkbox-label {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      color: #666;
      cursor: pointer;
    }

    .forgot-link {
      color: #667eea;
      text-decoration: none;
      font-size: 0.9rem;
    }

    .forgot-link:hover {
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
  `]
})
export class LoginComponent {
  credentials = {
    email: '',
    password: ''
  };
  rememberMe = false;
  loading = false;
  error = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  onSubmit(): void {
    if (!this.credentials.email || !this.credentials.password) {
      return;
    }

    this.loading = true;
    this.error = '';

    this.authService.login(this.credentials.email, this.credentials.password).subscribe({
      next: (response) => {
        console.log('Login success response:', response);
        if (response && response.success) {
          this.router.navigate(['/dashboard']);
        } else {
          this.error = response?.message || 'Login failed';
          this.loading = false;
        }
      },
      error: (err) => {
        console.error('Login error:', err);
        // Handle different error response structures
        if (err.error?.message) {
          this.error = err.error.message;
        } else if (err.error?.error?.message) {
          this.error = err.error.error.message;
        } else if (typeof err.error === 'string') {
          this.error = err.error;
        } else {
          this.error = 'Login failed. Please check your credentials and try again.';
        }
        this.loading = false;
      }
    });
  }
}
