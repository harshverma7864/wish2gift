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
  `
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
