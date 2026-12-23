import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { LanguageSwitcherComponent } from '../language-switcher/language-switcher.component';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, TranslateModule, LanguageSwitcherComponent],
  template: `
    <nav class="navbar">
      <div class="container navbar-container">
        <!-- Logo -->
        <a routerLink="/" class="logo">
          <img src="assets/images/logo.jpeg" alt="Wish2Gift Logo" class="logo-img" />
          <span class="logo-text">Wish2Gift</span>
        </a>
        
        <!-- Desktop Navigation -->
        <div class="nav-links">
          <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{exact: true}">
            {{ 'NAVBAR.HOME' | translate }}
          </a>
          
          @if (authService.isLoggedIn()) {
            <a routerLink="/dashboard" routerLinkActive="active">
              {{ 'NAVBAR.DASHBOARD' | translate }}
            </a>
            <a routerLink="/events/create" routerLinkActive="active">
              Create Event
            </a>
          }
        </div>
        
        <!-- Right Side -->
        <div class="nav-right">
          <app-language-switcher></app-language-switcher>
          
          @if (authService.isLoggedIn()) {
            <div class="user-menu">
              <span class="user-name">{{ user?.firstName }} {{ user?.lastName }}</span>
              <button class="btn btn-secondary btn-sm" (click)="logout()">
                {{ 'NAVBAR.LOGOUT' | translate }}
              </button>
            </div>
          } @else {
            <a routerLink="/login" class="btn btn-outline btn-sm">
              {{ 'NAVBAR.LOGIN' | translate }}
            </a>
            <a routerLink="/register" class="btn btn-primary btn-sm">
              {{ 'NAVBAR.REGISTER' | translate }}
            </a>
          }
        </div>
        
        <!-- Mobile Menu Toggle -->
        <button class="mobile-menu-btn" (click)="toggleMobileMenu()">
          <span></span>
          <span></span>
          <span></span>
        </button>
      </div>
      
      <!-- Mobile Menu -->
      @if (isMobileMenuOpen) {
        <div class="mobile-menu">
          <a routerLink="/" (click)="closeMobileMenu()">{{ 'NAVBAR.HOME' | translate }}</a>
          @if (authService.isLoggedIn()) {
            <a routerLink="/dashboard" (click)="closeMobileMenu()">{{ 'NAVBAR.DASHBOARD' | translate }}</a>
            <a routerLink="/events/create" (click)="closeMobileMenu()">Create Event</a>
            <button class="btn btn-secondary" (click)="logout()">{{ 'NAVBAR.LOGOUT' | translate }}</button>
          } @else {
            <a routerLink="/login" (click)="closeMobileMenu()">{{ 'NAVBAR.LOGIN' | translate }}</a>
            <a routerLink="/register" (click)="closeMobileMenu()">{{ 'NAVBAR.REGISTER' | translate }}</a>
          }
          <app-language-switcher></app-language-switcher>
        </div>
      }
    </nav>
  `,
  styles: [`
    .navbar {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      height: 70px;
      background: rgba(255, 255, 255, 0.95);
      backdrop-filter: blur(10px);
      border-bottom: 1px solid var(--border-color);
      z-index: 1000;
    }
    
    .navbar-container {
      display: flex;
      align-items: center;
      justify-content: space-between;
      height: 100%;
    }
    
    .logo {
      display: flex;
      align-items: center;
      gap: 8px;
      text-decoration: none;
    }
    
    .logo-img {
      height: 40px;
      width: auto;
      border-radius: 8px;
      object-fit: contain;
    }
    
    .logo-text {
      font-size: 1.25rem;
      font-weight: 700;
      background: var(--gradient-primary);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
    
    .nav-links {
      display: flex;
      gap: 24px;
      
      a {
        color: var(--text-secondary);
        font-weight: 500;
        padding: 8px 0;
        border-bottom: 2px solid transparent;
        transition: all 0.2s ease;
        
        &:hover, &.active {
          color: var(--primary);
          border-bottom-color: var(--primary);
        }
      }
    }
    
    .nav-right {
      display: flex;
      align-items: center;
      gap: 16px;
    }
    
    .user-menu {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    
    .user-name {
      font-weight: 500;
      color: var(--text-primary);
    }
    
    .mobile-menu-btn {
      display: none;
      flex-direction: column;
      gap: 4px;
      background: none;
      border: none;
      cursor: pointer;
      padding: 8px;
      
      span {
        width: 24px;
        height: 2px;
        background: var(--text-primary);
        border-radius: 2px;
      }
    }
    
    .mobile-menu {
      display: none;
      position: absolute;
      top: 70px;
      left: 0;
      right: 0;
      background: white;
      padding: 16px;
      border-bottom: 1px solid var(--border-color);
      flex-direction: column;
      gap: 12px;
      
      a {
        padding: 12px;
        color: var(--text-primary);
        border-radius: var(--radius-md);
        
        &:hover {
          background: var(--bg-tertiary);
        }
      }
    }
    
    @media (max-width: 768px) {
      .nav-links, .nav-right {
        display: none;
      }
      
      .mobile-menu-btn {
        display: flex;
      }
      
      .mobile-menu {
        display: flex;
      }
    }
  `]
})
export class NavbarComponent {
  isMobileMenuOpen = false;
  user: any = null;
  
  constructor(public authService: AuthService, private router: Router) {
    this.user = this.authService.getUser();
    this.authService.currentUser$.subscribe(user => {
      this.user = user;
    });
  }
  
  toggleMobileMenu(): void {
    this.isMobileMenuOpen = !this.isMobileMenuOpen;
  }
  
  closeMobileMenu(): void {
    this.isMobileMenuOpen = false;
  }
  
  logout(): void {
    this.authService.logout();
    this.closeMobileMenu();
    this.router.navigate(['/']);
  }
}
