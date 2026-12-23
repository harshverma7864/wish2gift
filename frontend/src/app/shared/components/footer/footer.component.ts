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
            <a routerLink="/help">{{ 'FOOTER.HOW_IT_WORKS' | translate }}</a>
            <a routerLink="/help">{{ 'FOOTER.FAQ' | translate }}</a>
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
  `
})
export class FooterComponent {}
