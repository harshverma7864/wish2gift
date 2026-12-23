import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';

import { CoupleComponent } from '../../shared/components/couple/couple.component';

import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CoupleComponent, CommonModule, RouterModule, TranslateModule],
  template: `
    <section class="hero">
      <div class="toran" aria-hidden="true"></div>
      <div class="container hero-grid">
        <div>
          <h1>{{ 'HOME.HERO_TITLE' | translate }}</h1>
          <p class="hero-subtitle">{{ 'HOME.HERO_SUBTITLE' | translate }}</p>
          <div class="hero-buttons">
            @if (auth.isLoggedIn()) {
              <a routerLink="/events/create" class="btn btn-primary btn-lg">{{ 'DASHBOARD.CREATE_EVENT' | translate }}</a>
              <a routerLink="/dashboard" class="btn btn-outline btn-lg">{{ 'NAVBAR.DASHBOARD' | translate }}</a>
            } @else {
              <a routerLink="/register" class="btn btn-primary btn-lg">{{ 'HOME.CREATE_REGISTRY' | translate }}</a>
              <a routerLink="/login" class="btn btn-outline btn-lg">{{ 'HOME.LOGIN' | translate }}</a>
            }
          </div>
        </div>
        <div class="hero-art"><app-couple></app-couple></div>
      </div>
      <div class="petals" aria-hidden="true">
        @for (p of [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]; track p) { <i></i> }
      </div>
    </section>

    <section class="how-it-works container">
      <h2>{{ 'HOME.HOW_IT_WORKS' | translate }}</h2>
      <div class="steps">
        @for (n of [1, 2, 3, 4]; track n) {
          <div class="step">
            <h3>{{ 'HOME.STEP' + n + '_TITLE' | translate }}</h3>
            <p>{{ 'HOME.STEP' + n + '_DESC' | translate }}</p>
          </div>
        }
      </div>
    </section>

    <section class="features container">
      <h2>{{ 'HOME.FEATURES_TITLE' | translate }}</h2>
      <div class="bento">
        <div class="feature feature-cash">
          <h3>{{ 'HOME.FEATURE_CASH_FUND' | translate }}</h3>
          <p>{{ 'HOME.FEATURE_CASH_FUND_DESC' | translate }}</p>
        </div>
        <div class="feature feature-secure">
          <h3>{{ 'HOME.FEATURE_SECURE' | translate }}</h3>
          <p>{{ 'HOME.FEATURE_SECURE_DESC' | translate }}</p>
        </div>
        <div class="feature feature-share">
          <h3>{{ 'HOME.FEATURE_EASY_SHARE' | translate }}</h3>
          <p>{{ 'HOME.FEATURE_EASY_SHARE_DESC' | translate }}</p>
        </div>
        <div class="feature feature-upi">
          <h3>{{ 'HOME.FEATURE_UPI' | translate }}</h3>
          <p>{{ 'HOME.FEATURE_UPI_DESC' | translate }}</p>
        </div>
      </div>
    </section>

    @if (!auth.isLoggedIn()) {
    <section class="cta container">
      <div class="cta-box">
        <app-couple></app-couple>
        <h2>{{ 'HOME.CTA_TITLE' | translate }}</h2>
        <p>{{ 'HOME.CTA_SUBTITLE' | translate }}</p>
        <a routerLink="/register" class="btn btn-primary btn-lg">{{ 'HOME.GET_STARTED' | translate }}</a>
      </div>
    </section>
    }
  `
})
export class HomeComponent {
  constructor(public auth: AuthService) {}
}
