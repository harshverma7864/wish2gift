import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [CommonModule, RouterLink, TranslateModule],
  template: `
    <footer class="footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-brand">
            <div class="logo">
              <img src="assets/images/logo.jpeg" alt="Wish2Gift Logo" class="logo-img" />
              <span class="logo-text">Wish2Gift</span>
            </div>
            <p class="tagline">{{ 'FOOTER.TAGLINE' | translate }}</p>
            <p class="tagline-hindi">भारत का पसंदीदा गिफ्ट रजिस्ट्री</p>
          </div>
          
          <div class="footer-links">
            <h4>{{ 'FOOTER.QUICK_LINKS' | translate }}</h4>
            <a routerLink="/">{{ 'NAVBAR.HOME' | translate }}</a>
            <a routerLink="/events/create">Create Event</a>
            <a href="#">{{ 'FOOTER.HOW_IT_WORKS' | translate }}</a>
            <a href="#">{{ 'FOOTER.FAQ' | translate }}</a>
          </div>
          
          <div class="footer-links">
            <h4>{{ 'FOOTER.LEGAL' | translate }}</h4>
            <a href="#">{{ 'FOOTER.FAQ' | translate }}</a>
            <a href="#">{{ 'FOOTER.CONTACT' | translate }}</a>
            <a href="#">{{ 'FOOTER.PRIVACY' | translate }}</a>
            <a href="#">{{ 'FOOTER.TERMS' | translate }}</a>
          </div>
          
          <div class="footer-payment">
            <h4>Payment Methods</h4>
            <div class="payment-icons">
              <span class="payment-badge">UPI</span>
              <span class="payment-badge">Cards</span>
              <span class="payment-badge">Net Banking</span>
            </div>
            <p class="secure-text">🔒 Secured by Razorpay</p>
          </div>
        </div>
        
        <div class="footer-bottom">
          <p>{{ 'FOOTER.COPYRIGHT' | translate }}</p>
          <p class="made-in">Made with ❤️ in India | भारत में ❤️ से बनाया गया</p>
        </div>
      </div>
    </footer>
  `,
  styles: [`
    .footer {
      background: var(--text-primary);
      color: white;
      padding: var(--space-12) 0 var(--space-6);
      margin-top: auto;
    }
    
    .footer-content {
      display: grid;
      grid-template-columns: 2fr 1fr 1fr 1.5fr;
      gap: var(--space-8);
      margin-bottom: var(--space-8);
    }
    
    .footer-brand {
      .logo {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: var(--space-4);
      }
      
      .logo-icon {
        font-size: 1.5rem;
      }
      
      .logo-img {
        height: 32px;
        width: auto;
        border-radius: 6px;
        object-fit: contain;
      }
      
      .logo-text {
        font-size: 1.25rem;
        font-weight: 700;
        color: white;
      }
      
      .tagline {
        color: var(--text-muted);
        margin-bottom: var(--space-1);
      }
      
      .tagline-hindi {
        color: var(--text-muted);
        font-family: 'Noto Sans Devanagari', sans-serif;
      }
    }
    
    .footer-links {
      h4 {
        color: white;
        margin-bottom: var(--space-4);
        font-size: 0.875rem;
        text-transform: uppercase;
        letter-spacing: 0.05em;
      }
      
      a {
        display: block;
        color: var(--text-muted);
        margin-bottom: var(--space-2);
        font-size: 0.875rem;
        
        &:hover {
          color: white;
        }
      }
    }
    
    .footer-payment {
      h4 {
        color: white;
        margin-bottom: var(--space-4);
        font-size: 0.875rem;
        text-transform: uppercase;
        letter-spacing: 0.05em;
      }
    }
    
    .payment-icons {
      display: flex;
      flex-wrap: wrap;
      gap: var(--space-2);
      margin-bottom: var(--space-4);
    }
    
    .payment-badge {
      background: rgba(255, 255, 255, 0.1);
      padding: var(--space-1) var(--space-3);
      border-radius: var(--radius-sm);
      font-size: 0.75rem;
    }
    
    .secure-text {
      color: var(--accent-green);
      font-size: 0.875rem;
    }
    
    .footer-bottom {
      border-top: 1px solid rgba(255, 255, 255, 0.1);
      padding-top: var(--space-6);
      display: flex;
      justify-content: space-between;
      align-items: center;
      color: var(--text-muted);
      font-size: 0.875rem;
    }
    
    .made-in {
      font-family: 'Noto Sans Devanagari', 'Inter', sans-serif;
    }
    
    @media (max-width: 768px) {
      .footer-content {
        grid-template-columns: 1fr 1fr;
      }
      
      .footer-bottom {
        flex-direction: column;
        gap: var(--space-2);
        text-align: center;
      }
    }
    
    @media (max-width: 480px) {
      .footer-content {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class FooterComponent {}
