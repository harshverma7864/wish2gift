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
      <div class="quick-links">
        <a class="quick-link" href="#getting-started">
          <span class="link-icon">🚀</span>
          <span>Getting Started</span>
        </a>
        <a class="quick-link" href="#events">
          <span class="link-icon">🎉</span>
          <span>Events</span>
        </a>
        <a class="quick-link" href="#payments">
          <span class="link-icon">💳</span>
          <span>Payments</span>
        </a>
        <a class="quick-link" href="#account">
          <span class="link-icon">👤</span>
          <span>Account</span>
        </a>
      </div>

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
  `,
  styles: [`
    .help-container {
      max-width: 900px;
      margin: 0 auto;
      padding: 2rem;
    }

    .help-header {
      margin-bottom: 2rem;
    }

    .back-link {
      color: #667eea;
      text-decoration: none;
      font-size: 0.9rem;
      display: inline-block;
      margin-bottom: 1rem;
    }

    .back-link:hover {
      text-decoration: underline;
    }

    .help-header h1 {
      color: #333;
      margin: 0 0 0.5rem 0;
    }

    .help-header p {
      color: #666;
      margin: 0;
    }

    .search-section {
      margin-bottom: 2rem;
    }

    .search-input {
      width: 100%;
      padding: 1rem 1.5rem;
      border: 1px solid #ddd;
      border-radius: 50px;
      font-size: 1rem;
      transition: border-color 0.3s, box-shadow 0.3s;
    }

    .search-input:focus {
      outline: none;
      border-color: #667eea;
      box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
    }

    .quick-links {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
      gap: 1rem;
      margin-bottom: 2rem;
    }

    .quick-link {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 0.5rem;
      padding: 1.5rem;
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      text-decoration: none;
      color: #333;
      transition: all 0.3s ease;
    }

    .quick-link:hover {
      transform: translateY(-3px);
      box-shadow: 0 5px 20px rgba(0,0,0,0.12);
    }

    .link-icon {
      font-size: 2rem;
    }

    .faq-section {
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      padding: 1.5rem;
      margin-bottom: 2rem;
    }

    .faq-section h2 {
      margin: 0 0 1.5rem 0;
      color: #333;
    }

    .faq-list {
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
    }

    .faq-item {
      border: 1px solid #eee;
      border-radius: 8px;
      overflow: hidden;
    }

    .faq-item.open {
      border-color: #667eea;
    }

    .faq-question {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 1rem;
      cursor: pointer;
      font-weight: 500;
      color: #333;
      background: #fafafa;
    }

    .faq-item.open .faq-question {
      background: #f0f4ff;
      color: #667eea;
    }

    .toggle-icon {
      font-size: 1.5rem;
      color: #888;
    }

    .faq-answer {
      padding: 1rem;
      color: #666;
      line-height: 1.6;
      border-top: 1px solid #eee;
    }

    .contact-section {
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      padding: 1.5rem;
      margin-bottom: 2rem;
    }

    .contact-section h2 {
      margin: 0 0 0.5rem 0;
      color: #333;
    }

    .contact-section > p {
      color: #666;
      margin: 0 0 1.5rem 0;
    }

    .contact-form {
      display: flex;
      flex-direction: column;
      gap: 1rem;
    }

    .form-group {
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
    }

    .form-group label {
      font-weight: 500;
      color: #333;
    }

    .form-group input,
    .form-group select,
    .form-group textarea {
      padding: 0.75rem 1rem;
      border: 1px solid #ddd;
      border-radius: 8px;
      font-size: 1rem;
    }

    .form-group input:focus,
    .form-group select:focus,
    .form-group textarea:focus {
      outline: none;
      border-color: #667eea;
    }

    .btn {
      padding: 0.75rem 1.5rem;
      border-radius: 8px;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
      border: none;
      align-self: flex-start;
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

    .message {
      margin-top: 1rem;
      padding: 1rem;
      border-radius: 8px;
    }

    .message.success {
      background: #d4edda;
      color: #155724;
    }

    .message.error {
      background: #f8d7da;
      color: #721c24;
    }

    .contact-info {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 1rem;
    }

    .contact-card {
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      padding: 1.5rem;
      text-align: center;
    }

    .contact-icon {
      font-size: 2.5rem;
      display: block;
      margin-bottom: 0.5rem;
    }

    .contact-card h3 {
      color: #333;
      margin: 0 0 0.25rem 0;
    }

    .contact-card p {
      color: #666;
      margin: 0;
    }

    @media (max-width: 600px) {
      .help-container {
        padding: 1rem;
      }
    }
  `]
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
