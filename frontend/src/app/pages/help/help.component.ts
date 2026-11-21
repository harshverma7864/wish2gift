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

      <!-- Contact Form -->
      <div class="contact-section">
        <h2>Still Need Help?</h2>
        <p>Our support team is here to assist you</p>

        <form (ngSubmit)="submitTicket()" class="contact-form">
          <div class="form-group">
            <label>Subject</label>
            <input type="text" [(ngModel)]="ticket.subject" name="subject" required
                   placeholder="Brief description of your issue">
          </div>

          <div class="form-group">
            <label>Category</label>
            <select [(ngModel)]="ticket.category" name="category" required>
              <option value="">Select a category</option>
              <option value="events">Events</option>
              <option value="payments">Payments & Payouts</option>
              <option value="account">Account Issues</option>
              <option value="technical">Technical Problems</option>
              <option value="other">Other</option>
            </select>
          </div>

          <div class="form-group">
            <label>Description</label>
            <textarea [(ngModel)]="ticket.description" name="description" rows="5" required
                      placeholder="Please describe your issue in detail"></textarea>
          </div>

          <button type="submit" class="btn btn-primary" [disabled]="submitting">
            {{ submitting ? 'Submitting...' : 'Submit Ticket' }}
          </button>
        </form>

        <div *ngIf="message" class="message" [class.success]="!isError" [class.error]="isError">
          {{ message }}
        </div>
      </div>

      <!-- Contact Info -->
      <div class="contact-info">
        <div class="contact-card">
          <span class="contact-icon">📧</span>
          <h3>Email Us</h3>
          <p>support&#64;giftwish.com</p>
        </div>
        <div class="contact-card">
          <span class="contact-icon">📞</span>
          <h3>Call Us</h3>
          <p>+91 1800-123-4567</p>
        </div>
        <div class="contact-card">
          <span class="contact-icon">💬</span>
          <h3>Live Chat</h3>
          <p>Available 9 AM - 6 PM IST</p>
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
  submitting = false;
  message = '';
  isError = false;

  ticket = {
    subject: '',
    category: '',
    description: ''
  };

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
      question: 'When will I receive my payouts?',
      answer: 'You can request a payout anytime once you have a minimum balance of ₹100. Payouts are typically processed within 3-5 business days and transferred directly to your linked bank account.',
      isOpen: false
    },
    {
      question: 'Is there a fee for using GiftWish?',
      answer: 'GiftWish charges a small platform fee of 2.5% on the total contributions received. Payment gateway charges may apply additionally based on the payment method used by contributors.',
      isOpen: false
    },
    {
      question: 'How do I add items to my wishlist?',
      answer: 'While creating or editing an event, you can add wishlist items. Each item can have a name, description, image, and target amount. Guests can then contribute towards specific items they want to gift you.',
      isOpen: false
    },
    {
      question: 'Can I edit my event after creating it?',
      answer: 'Yes, you can edit your event details, wishlist items, and other settings anytime from your Dashboard. Simply click on the event and select "Edit Event".',
      isOpen: false
    },
    {
      question: 'How do I track contributions?',
      answer: 'All contributions are tracked in real-time on your event dashboard. You can see who contributed, how much, and any messages they left. You can also see progress towards wishlist items.',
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

  submitTicket(): void {
    if (!this.ticket.subject || !this.ticket.category || !this.ticket.description) {
      this.message = 'Please fill in all fields';
      this.isError = true;
      return;
    }

    this.submitting = true;
    // Would call API here
    setTimeout(() => {
      this.message = 'Your support ticket has been submitted. We\'ll get back to you within 24 hours.';
      this.isError = false;
      this.submitting = false;
      this.ticket = { subject: '', category: '', description: '' };
    }, 1000);
  }
}
