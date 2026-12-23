import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterModule, TranslateModule],
  template: `
    <section class="hero">
      <div class="toran" aria-hidden="true"></div>
      <div class="container hero-grid">
        <div>
          <h1>{{ 'HOME.HERO_TITLE' | translate }}</h1>
          <p class="hero-subtitle">{{ 'HOME.HERO_SUBTITLE' | translate }}</p>
          <div class="hero-buttons">
            <a routerLink="/register" class="btn btn-primary btn-lg">{{ 'HOME.CREATE_REGISTRY' | translate }}</a>
            <a routerLink="/login" class="btn btn-outline btn-lg">{{ 'HOME.LOGIN' | translate }}</a>
          </div>
        </div>
        <div class="sample">
          <div class="sample-inner">
            <span class="sample-tag">{{ 'HOME.SAMPLE_TAG' | translate }}</span>
            <h3>{{ 'HOME.SAMPLE_TITLE' | translate }}</h3>
            <div class="sample-row">
              <p><span>{{ 'HOME.SAMPLE_ITEM1' | translate }}</span><span>72%</span></p>
              <div class="sample-bar"><i style="width: 72%"></i></div>
            </div>
            <div class="sample-row">
              <p><span>{{ 'HOME.SAMPLE_ITEM2' | translate }}</span><span>45%</span></p>
              <div class="sample-bar"><i style="width: 45%"></i></div>
            </div>
          </div>
        </div>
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

    <section class="cta container">
      <div class="cta-box">
        <h2>{{ 'HOME.CTA_TITLE' | translate }}</h2>
        <p>{{ 'HOME.CTA_SUBTITLE' | translate }}</p>
        <a routerLink="/register" class="btn btn-primary btn-lg">{{ 'HOME.GET_STARTED' | translate }}</a>
      </div>
    </section>
  `
})
export class HomeComponent {}
