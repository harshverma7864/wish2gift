import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';

interface FAQ {
  question: string;
  answer: string;
  isOpen: boolean;
}

@Component({
  selector: 'app-help',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, TranslateModule],
  template: `
    <div class="help-container">
      <div class="help-header">
        <a routerLink="/dashboard" class="back-link">← Back to Dashboard</a>
        <h1>❓ Help Center</h1>
        <p>Find answers to your questions or contact our support team</p>
      </div>

      <!-- Search -->
      <div class="search-section">
        <input type="text" [(ngModel)]="searchQuery" 
               placeholder="Search for help..." 
               class="search-input"
               (input)="filterFAQs()">
      </div>

      <!-- Quick Links -->

      <!-- FAQs -->
      <div class="faq-section">
        <h2>Frequently Asked Questions</h2>
        
        <div class="faq-list">
          <div *ngFor="let faq of filteredFAQs" class="faq-item" [class.open]="faq.isOpen">
            <div class="faq-question" (click)="toggleFAQ(faq)">
              <span>{{ faq.question }}</span>
              <span class="toggle-icon">{{ faq.isOpen ? '−' : '+' }}</span>
            </div>
            <div class="faq-answer" *ngIf="faq.isOpen">
              {{ faq.answer }}
            </div>
          </div>
        </div>
      </div>
    </div>
  `
})
export class HelpComponent {
  searchQuery = '';

  faqs: FAQ[] = [
    {
      question: 'How do I create an event?',
      answer: 'To create an event, go to your Dashboard and click on "Create Event". Fill in the event details like name, date, type, and description. You can also add a wishlist of items you\'d like to receive.',
      isOpen: false
    },
    {
      question: 'How do guests contribute to my event?',
      answer: 'Once you create an event, you\'ll get a unique shareable link. Share this link with your guests via WhatsApp, email, or social media. Guests can view your wishlist and contribute money towards specific items or make a general contribution.',
      isOpen: false
    },
    {
      question: 'When will I receive my money?',
      answer: 'Online payouts are not available yet. Wish2Gift is currently running in test mode, so no real money is collected.',
      isOpen: false
    },
    {
      question: 'Is there a fee for using Wish2Gift?',
      answer: 'Creating an event is free. Guests pay a 2.5% platform fee, a 2% payment gateway fee and 18% GST on those fees, on top of their gift. The host is credited the full gift amount.',
      isOpen: false
    },
    {
      question: 'How do I add items to my wishlist?',
      answer: 'Add wishlist items while creating your event. Each item has a name, a short description and a target amount.',
      isOpen: false
    },
    {
      question: 'Can I edit my event after creating it?',
      answer: 'Editing an event is not available yet. Please check the details carefully before you create it.',
      isOpen: false
    },
    {
      question: 'How do I track contributions?',
      answer: 'Your dashboard shows the total collected for each event, and the event page shows progress for each wishlist item.',
      isOpen: false
    },
    {
      question: 'What payment methods are supported?',
      answer: 'We support all major payment methods including UPI, credit/debit cards, net banking, and popular wallets like Paytm and PhonePe.',
      isOpen: false
    }
  ];

  filteredFAQs: FAQ[] = [...this.faqs];

  toggleFAQ(faq: FAQ): void {
    faq.isOpen = !faq.isOpen;
  }

  filterFAQs(): void {
    const query = this.searchQuery.toLowerCase();
    if (!query) {
      this.filteredFAQs = [...this.faqs];
    } else {
      this.filteredFAQs = this.faqs.filter(faq => 
        faq.question.toLowerCase().includes(query) || 
        faq.answer.toLowerCase().includes(query)
      );
    }
  }
}
