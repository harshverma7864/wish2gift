import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterModule, TranslateModule],
  template: `
    <div class="home-container">
      <!-- Hero Section -->
      <section class="hero">
        <div class="hero-content">
          <h1>{{ 'HOME.HERO_TITLE' | translate }}</h1>
          <p class="hero-subtitle">{{ 'HOME.HERO_SUBTITLE' | translate }}</p>
          <div class="hero-buttons">
            <a routerLink="/register" class="btn btn-primary btn-lg">
              {{ 'HOME.CREATE_REGISTRY' | translate }}
            </a>
            <a routerLink="/login" class="btn btn-outline btn-lg">
              {{ 'HOME.LOGIN' | translate }}
            </a>
          </div>
        </div>
        <div class="hero-image">
          <div class="gift-illustration">🎁</div>
        </div>
      </section>

      <!-- How It Works -->
      <section class="how-it-works">
        <h2>{{ 'HOME.HOW_IT_WORKS' | translate }}</h2>
        <div class="steps">
          <div class="step">
            <div class="step-icon">📝</div>
            <h3>{{ 'HOME.STEP1_TITLE' | translate }}</h3>
            <p>{{ 'HOME.STEP1_DESC' | translate }}</p>
          </div>
          <div class="step">
            <div class="step-icon">📋</div>
            <h3>{{ 'HOME.STEP2_TITLE' | translate }}</h3>
            <p>{{ 'HOME.STEP2_DESC' | translate }}</p>
          </div>
          <div class="step">
            <div class="step-icon">📤</div>
            <h3>{{ 'HOME.STEP3_TITLE' | translate }}</h3>
            <p>{{ 'HOME.STEP3_DESC' | translate }}</p>
          </div>
          <div class="step">
            <div class="step-icon">💰</div>
            <h3>{{ 'HOME.STEP4_TITLE' | translate }}</h3>
            <p>{{ 'HOME.STEP4_DESC' | translate }}</p>
          </div>
        </div>
      </section>

      <!-- Features -->
      <section class="features">
        <h2>{{ 'HOME.FEATURES_TITLE' | translate }}</h2>
        <div class="feature-grid">
          <div class="feature-card">
            <div class="feature-icon">💵</div>
            <h3>{{ 'HOME.FEATURE_CASH_FUND' | translate }}</h3>
            <p>{{ 'HOME.FEATURE_CASH_FUND_DESC' | translate }}</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">🔒</div>
            <h3>{{ 'HOME.FEATURE_SECURE' | translate }}</h3>
            <p>{{ 'HOME.FEATURE_SECURE_DESC' | translate }}</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">📱</div>
            <h3>{{ 'HOME.FEATURE_EASY_SHARE' | translate }}</h3>
            <p>{{ 'HOME.FEATURE_EASY_SHARE_DESC' | translate }}</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">🇮🇳</div>
            <h3>{{ 'HOME.FEATURE_UPI' | translate }}</h3>
            <p>{{ 'HOME.FEATURE_UPI_DESC' | translate }}</p>
          </div>
        </div>
      </section>

      <!-- CTA Section -->
      <section class="cta">
        <h2>{{ 'HOME.CTA_TITLE' | translate }}</h2>
        <p>{{ 'HOME.CTA_SUBTITLE' | translate }}</p>
        <a routerLink="/register" class="btn btn-primary btn-lg">
          {{ 'HOME.GET_STARTED' | translate }}
        </a>
      </section>
    </div>
  `,
  styles: [`
    .home-container {
      min-height: 100vh;
    }

    .hero {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 4rem 2rem;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      min-height: 70vh;
    }

    .hero-content {
      flex: 1;
      max-width: 600px;
    }

    .hero h1 {
      font-size: 3rem;
      margin-bottom: 1rem;
      line-height: 1.2;
    }

    .hero-subtitle {
      font-size: 1.25rem;
      margin-bottom: 2rem;
      opacity: 0.9;
    }

    .hero-buttons {
      display: flex;
      gap: 1rem;
    }

    .hero-image {
      flex: 1;
      display: flex;
      justify-content: center;
      align-items: center;
    }

    .gift-illustration {
      font-size: 12rem;
      animation: float 3s ease-in-out infinite;
    }

    @keyframes float {
      0%, 100% { transform: translateY(0); }
      50% { transform: translateY(-20px); }
    }

    .btn {
      display: inline-block;
      padding: 0.75rem 1.5rem;
      border-radius: 8px;
      text-decoration: none;
      font-weight: 600;
      transition: all 0.3s ease;
      cursor: pointer;
    }

    .btn-primary {
      background: #ff6b6b;
      color: white;
      border: 2px solid #ff6b6b;
    }

    .btn-primary:hover {
      background: #ee5a5a;
      border-color: #ee5a5a;
    }

    .btn-outline {
      background: transparent;
      color: white;
      border: 2px solid white;
    }

    .btn-outline:hover {
      background: white;
      color: #667eea;
    }

    .btn-lg {
      padding: 1rem 2rem;
      font-size: 1.1rem;
    }

    .how-it-works {
      padding: 4rem 2rem;
      text-align: center;
      background: #f8f9fa;
    }

    .how-it-works h2 {
      font-size: 2rem;
      margin-bottom: 3rem;
      color: #333;
    }

    .steps {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 2rem;
      max-width: 1200px;
      margin: 0 auto;
    }

    .step {
      padding: 2rem;
      background: white;
      border-radius: 12px;
      box-shadow: 0 4px 15px rgba(0,0,0,0.1);
    }

    .step-icon {
      font-size: 3rem;
      margin-bottom: 1rem;
    }

    .step h3 {
      color: #667eea;
      margin-bottom: 0.5rem;
    }

    .step p {
      color: #666;
      line-height: 1.6;
    }

    .features {
      padding: 4rem 2rem;
      text-align: center;
    }

    .features h2 {
      font-size: 2rem;
      margin-bottom: 3rem;
      color: #333;
    }

    .feature-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 2rem;
      max-width: 1200px;
      margin: 0 auto;
    }

    .feature-card {
      padding: 2rem;
      border: 1px solid #eee;
      border-radius: 12px;
      transition: transform 0.3s ease, box-shadow 0.3s ease;
    }

    .feature-card:hover {
      transform: translateY(-5px);
      box-shadow: 0 10px 30px rgba(0,0,0,0.1);
    }

    .feature-icon {
      font-size: 3rem;
      margin-bottom: 1rem;
    }

    .feature-card h3 {
      color: #333;
      margin-bottom: 0.5rem;
    }

    .feature-card p {
      color: #666;
      line-height: 1.6;
    }

    .cta {
      padding: 4rem 2rem;
      text-align: center;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .cta h2 {
      font-size: 2rem;
      margin-bottom: 1rem;
    }

    .cta p {
      font-size: 1.1rem;
      margin-bottom: 2rem;
      opacity: 0.9;
    }

    @media (max-width: 768px) {
      .hero {
        flex-direction: column;
        text-align: center;
        padding: 2rem 1rem;
      }

      .hero h1 {
        font-size: 2rem;
      }

      .hero-buttons {
        flex-direction: column;
      }

      .gift-illustration {
        font-size: 6rem;
      }
    }
  `]
})
export class HomeComponent {}
