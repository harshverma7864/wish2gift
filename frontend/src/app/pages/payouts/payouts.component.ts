import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { ApiService } from '../../core/services/api.service';

interface Payout {
  id: string;
  eventName: string;
  amount: number;
  status: string;
  requestedDate: string;
  processedDate?: string;
}

@Component({
  selector: 'app-payouts',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, TranslateModule],
  template: `
    <div class="payouts-container">
      <div class="payouts-header">
        <a routerLink="/dashboard" class="back-link">← Back to Dashboard</a>
        <h1>💳 Payouts</h1>
        <p>Manage your earnings and request withdrawals</p>
      </div>

      <!-- Balance Card -->
      <div class="balance-card">
        <div class="balance-info">
          <span class="balance-label">Available Balance</span>
          <span class="balance-amount">₹{{ availableBalance | number }}</span>
        </div>
        <button class="btn btn-primary" (click)="showRequestForm = true" [disabled]="availableBalance <= 0">
          Request Payout
        </button>
      </div>

      <!-- Request Payout Form -->
      <div *ngIf="showRequestForm" class="request-form-card">
        <h3>Request Payout</h3>
        <form (ngSubmit)="requestPayout()">
          <div class="form-group">
            <label>Amount (₹)</label>
            <input type="number" [(ngModel)]="requestAmount" name="amount" 
                   [max]="availableBalance" min="100" required>
            <small>Minimum: ₹100 | Maximum: ₹{{ availableBalance | number }}</small>
          </div>

          <div class="form-group">
            <label>Bank Account</label>
            <select [(ngModel)]="selectedAccount" name="account" required>
              <option value="">Select bank account</option>
              <option value="hdfc">HDFC Bank - ****4521</option>
              <option value="sbi">SBI - ****8832</option>
              <option value="add">+ Add new bank account</option>
            </select>
          </div>

          <div class="form-actions">
            <button type="button" class="btn btn-outline" (click)="showRequestForm = false">
              Cancel
            </button>
            <button type="submit" class="btn btn-primary" [disabled]="processing">
              {{ processing ? 'Processing...' : 'Submit Request' }}
            </button>
          </div>
        </form>
      </div>

      <!-- Payout History -->
      <div class="history-section">
        <h2>Payout History</h2>

        <div *ngIf="loading" class="loading">Loading payouts...</div>

        <div *ngIf="!loading && payouts.length === 0" class="empty-state">
          <div class="empty-icon">📭</div>
          <h3>No Payouts Yet</h3>
          <p>When you request payouts, they'll appear here.</p>
        </div>

        <div *ngIf="!loading && payouts.length > 0" class="payouts-list">
          <div *ngFor="let payout of payouts" class="payout-item">
            <div class="payout-info">
              <span class="payout-event">{{ payout.eventName }}</span>
              <span class="payout-date">{{ payout.requestedDate | date:'mediumDate' }}</span>
            </div>
            <div class="payout-amount">
              <span class="amount">₹{{ payout.amount | number }}</span>
              <span class="status" [class]="payout.status.toLowerCase()">
                {{ payout.status }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- Bank Accounts Section -->
      <div class="bank-section">
        <h2>Bank Accounts</h2>
        <div class="bank-cards">
          <div class="bank-card">
            <div class="bank-icon">🏦</div>
            <div class="bank-info">
              <span class="bank-name">HDFC Bank</span>
              <span class="bank-number">****4521</span>
            </div>
            <span class="primary-badge">Primary</span>
          </div>
          <div class="bank-card add-bank">
            <span class="add-icon">+</span>
            <span>Add Bank Account</span>
          </div>
        </div>
      </div>

      <div *ngIf="message" class="message" [class.success]="!isError" [class.error]="isError">
        {{ message }}
      </div>
    </div>
  `,
  styles: [`
    .payouts-container {
      max-width: 900px;
      margin: 0 auto;
      padding: 2rem;
    }

    .payouts-header {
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

    .payouts-header h1 {
      color: #333;
      margin: 0 0 0.5rem 0;
    }

    .payouts-header p {
      color: #666;
      margin: 0;
    }

    .balance-card {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 16px;
      padding: 2rem;
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 2rem;
      color: white;
    }

    .balance-info {
      display: flex;
      flex-direction: column;
    }

    .balance-label {
      font-size: 0.9rem;
      opacity: 0.9;
    }

    .balance-amount {
      font-size: 2.5rem;
      font-weight: 700;
    }

    .request-form-card {
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      padding: 1.5rem;
      margin-bottom: 2rem;
    }

    .request-form-card h3 {
      margin: 0 0 1.5rem 0;
      color: #333;
    }

    .form-group {
      margin-bottom: 1rem;
    }

    .form-group label {
      display: block;
      margin-bottom: 0.5rem;
      font-weight: 500;
      color: #333;
    }

    .form-group input,
    .form-group select {
      width: 100%;
      padding: 0.75rem 1rem;
      border: 1px solid #ddd;
      border-radius: 8px;
      font-size: 1rem;
    }

    .form-group input:focus,
    .form-group select:focus {
      outline: none;
      border-color: #667eea;
    }

    .form-group small {
      color: #888;
      font-size: 0.8rem;
    }

    .form-actions {
      display: flex;
      gap: 1rem;
      justify-content: flex-end;
      margin-top: 1.5rem;
    }

    .btn {
      padding: 0.75rem 1.5rem;
      border-radius: 8px;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
      border: none;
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

    .btn-outline {
      background: transparent;
      border: 1px solid #ddd;
      color: #333;
    }

    .history-section {
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      padding: 1.5rem;
      margin-bottom: 2rem;
    }

    .history-section h2 {
      margin: 0 0 1.5rem 0;
      color: #333;
    }

    .loading {
      text-align: center;
      padding: 2rem;
      color: #666;
    }

    .empty-state {
      text-align: center;
      padding: 2rem;
    }

    .empty-icon {
      font-size: 3rem;
      margin-bottom: 1rem;
    }

    .empty-state h3 {
      color: #333;
      margin: 0 0 0.5rem 0;
    }

    .empty-state p {
      color: #666;
      margin: 0;
    }

    .payouts-list {
      display: flex;
      flex-direction: column;
      gap: 1rem;
    }

    .payout-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 1rem;
      border: 1px solid #eee;
      border-radius: 8px;
    }

    .payout-info {
      display: flex;
      flex-direction: column;
    }

    .payout-event {
      font-weight: 500;
      color: #333;
    }

    .payout-date {
      font-size: 0.85rem;
      color: #888;
    }

    .payout-amount {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .amount {
      font-size: 1.2rem;
      font-weight: 600;
      color: #333;
    }

    .status {
      padding: 0.25rem 0.75rem;
      border-radius: 20px;
      font-size: 0.8rem;
      font-weight: 500;
    }

    .status.completed {
      background: #d4edda;
      color: #155724;
    }

    .status.pending {
      background: #fff3cd;
      color: #856404;
    }

    .status.processing {
      background: #cce5ff;
      color: #004085;
    }

    .bank-section {
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      padding: 1.5rem;
    }

    .bank-section h2 {
      margin: 0 0 1.5rem 0;
      color: #333;
    }

    .bank-cards {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 1rem;
    }

    .bank-card {
      display: flex;
      align-items: center;
      gap: 1rem;
      padding: 1rem;
      border: 1px solid #eee;
      border-radius: 8px;
    }

    .bank-icon {
      font-size: 2rem;
    }

    .bank-info {
      display: flex;
      flex-direction: column;
      flex: 1;
    }

    .bank-name {
      font-weight: 500;
      color: #333;
    }

    .bank-number {
      font-size: 0.85rem;
      color: #888;
    }

    .primary-badge {
      background: #e8f5e9;
      color: #2e7d32;
      padding: 0.25rem 0.5rem;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 500;
    }

    .add-bank {
      border-style: dashed;
      cursor: pointer;
      justify-content: center;
      color: #667eea;
    }

    .add-bank:hover {
      border-color: #667eea;
      background: #f8f9ff;
    }

    .add-icon {
      font-size: 1.5rem;
    }

    .message {
      margin-top: 1rem;
      padding: 1rem;
      border-radius: 8px;
      text-align: center;
    }

    .message.success {
      background: #d4edda;
      color: #155724;
    }

    .message.error {
      background: #f8d7da;
      color: #721c24;
    }

    @media (max-width: 600px) {
      .balance-card {
        flex-direction: column;
        text-align: center;
        gap: 1rem;
      }
      
      .payouts-container {
        padding: 1rem;
      }
    }
  `]
})
export class PayoutsComponent implements OnInit {
  availableBalance = 15000; // This would come from API
  showRequestForm = false;
  requestAmount = 0;
  selectedAccount = '';
  processing = false;
  loading = true;
  message = '';
  isError = false;
  
  payouts: Payout[] = [];

  constructor(private apiService: ApiService) {}

  ngOnInit(): void {
    this.loadPayouts();
  }

  loadPayouts(): void {
    this.loading = true;
    // Mock data for now - would call API
    setTimeout(() => {
      this.payouts = [
        {
          id: '1',
          eventName: 'Wedding Celebration',
          amount: 25000,
          status: 'COMPLETED',
          requestedDate: '2024-01-15',
          processedDate: '2024-01-18'
        },
        {
          id: '2',
          eventName: 'Birthday Party',
          amount: 5000,
          status: 'PENDING',
          requestedDate: '2024-02-01'
        }
      ];
      this.loading = false;
    }, 500);
  }

  requestPayout(): void {
    if (this.requestAmount < 100 || this.requestAmount > this.availableBalance) {
      this.message = 'Invalid amount';
      this.isError = true;
      return;
    }

    if (!this.selectedAccount || this.selectedAccount === 'add') {
      this.message = 'Please select a bank account';
      this.isError = true;
      return;
    }

    this.processing = true;
    // Would call API here
    setTimeout(() => {
      this.message = 'Payout request submitted successfully!';
      this.isError = false;
      this.processing = false;
      this.showRequestForm = false;
      this.availableBalance -= this.requestAmount;
      this.requestAmount = 0;
      this.loadPayouts();
    }, 1000);
  }
}
