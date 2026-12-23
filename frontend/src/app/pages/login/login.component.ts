import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, ActivatedRoute } from '@angular/router';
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
  `
})
export class LoginComponent {
  credentials = {
    email: '',
    password: ''
  };
  loading = false;
  error = '';

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  onSubmit(): void {
    if (!this.credentials.email || !this.credentials.password) {
      return;
    }

    this.loading = true;
    this.error = '';

    this.authService.login(this.credentials.email, this.credentials.password).subscribe({
      next: (response) => {
        if (response && response.success) {
          this.router.navigateByUrl(this.route.snapshot.queryParamMap.get('returnUrl') || '/dashboard');
        } else {
          this.error = response?.message || 'Login failed';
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
          this.error = 'Login failed. Please check your credentials and try again.';
        }
        this.loading = false;
      }
    });
  }
}
