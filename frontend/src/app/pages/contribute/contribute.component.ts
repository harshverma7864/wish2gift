import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ApiService } from '../../core/services/api.service';
import { RazorpayService, RazorpayOptions, RazorpayResponse } from '../../core/services/razorpay.service';

interface ContributionDetails {
  eventId: string;
  eventName: string;
  itemId?: string;
  itemName?: string;
  targetAmount?: number;
  collectedAmount?: number;
  hostName: string;
}

interface FeeBreakdown {
  contributionAmount: number;
  platformFee: number;
  gatewayFee: number;
  gst: number;
  totalFees: number;
  total: number;
}

interface PaymentOrder {
  razorpayOrderId: string;
  keyId: string;
  amountInPaise: number;
}

@Component({
  selector: 'app-contribute',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, TranslateModule],
  template: `
    <div class="contribute-container">
      <div class="contribute-card" *ngIf="details">
        <!-- Header -->
        <div class="contribute-header">
          <a [routerLink]="['/events', details.eventId]" class="back-link">
            ← {{ 'COMMON.BACK' | translate }}
          </a>
          <h1>{{ 'CONTRIBUTE.TITLE' | translate }}</h1>
          <p class="event-info">
            {{ details.eventName }}
            <span *ngIf="details.itemName"> - {{ details.itemName }}</span>
          </p>
        </div>

        <!-- Progress (if item specific) -->
        <div class="item-progress" *ngIf="details.itemId && details.targetAmount">
          <div class="progress-info">
            <span>₹{{ details.collectedAmount | number }} {{ 'CONTRIBUTE.OF' | translate }} ₹{{ details.targetAmount | number }}</span>
            <span>{{ progressPercent | number:'1.0-0' }}%</span>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" [style.width.%]="progressPercent"></div>
          </div>
        </div>

        <!-- Contribution Form -->
        <form (ngSubmit)="processPayment()" #contributeForm="ngForm">
          <!-- Contributor Details -->
          <div class="section">
            <h3>{{ 'CONTRIBUTE.YOUR_DETAILS' | translate }}</h3>
            
            <div class="form-group">
              <label>{{ 'CONTRIBUTE.NAME' | translate }} *</label>
              <input 
                type="text"
                [(ngModel)]="contributor.name"
                name="name"
                required
                class="form-control"
                placeholder="{{ 'CONTRIBUTE.NAME_PLACEHOLDER' | translate }}"
              />
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>{{ 'CONTRIBUTE.EMAIL' | translate }} *</label>
                <input 
                  type="email"
                  [(ngModel)]="contributor.email"
                  name="email"
                  required
                  email
                  class="form-control"
                  placeholder="{{ 'CONTRIBUTE.EMAIL_PLACEHOLDER' | translate }}"
                />
              </div>

              <div class="form-group">
                <label>{{ 'CONTRIBUTE.PHONE' | translate }} *</label>
                <input 
                  type="tel"
                  [(ngModel)]="contributor.phone"
                  name="phone"
                  required
                  pattern="[6-9][0-9]{9}"
                  class="form-control"
                  placeholder="{{ 'CONTRIBUTE.PHONE_PLACEHOLDER' | translate }}"
                />
              </div>
            </div>
          </div>

          <!-- Amount Section -->
          <div class="section">
            <h3>{{ 'CONTRIBUTE.SELECT_AMOUNT' | translate }}</h3>
            
            <div class="preset-amounts">
              <button 
                type="button"
                *ngFor="let amount of presetAmounts"
                class="preset-btn"
                [class.selected]="contribution.amount === amount"
                (click)="setAmount(amount)"
              >
                ₹{{ amount | number }}
              </button>
            </div>

            <div class="form-group">
              <label>{{ 'CONTRIBUTE.CUSTOM_AMOUNT' | translate }}</label>
              <div class="amount-input">
                <span class="currency">₹</span>
                <input 
                  type="number"
                  [(ngModel)]="contribution.amount"
                  name="amount"
                  required
                  min="100"
                  max="500000"
                  class="form-control"
                  placeholder="0"
                  (ngModelChange)="calculateFees()"
                />
              </div>
              <small class="hint">{{ 'CONTRIBUTE.MIN_AMOUNT' | translate }}: ₹100</small>
            </div>
          </div>

          <!-- Fee Breakdown -->
          <div class="fee-breakdown" *ngIf="fees && contribution.amount >= 100">
            <h4>{{ 'CONTRIBUTE.FEE_BREAKDOWN' | translate }}</h4>
            <div class="fee-item">
              <span>{{ 'CONTRIBUTE.YOUR_CONTRIBUTION' | translate }}</span>
              <span>₹{{ fees.contributionAmount | number }}</span>
            </div>
            <div class="fee-item sub">
              <span>{{ 'CONTRIBUTE.PLATFORM_FEE' | translate }} (2.5%)</span>
              <span>+ ₹{{ fees.platformFee | number:'1.2-2' }}</span>
            </div>
            <div class="fee-item sub">
              <span>{{ 'CONTRIBUTE.GATEWAY_FEE' | translate }} (2%)</span>
              <span>+ ₹{{ fees.gatewayFee | number:'1.2-2' }}</span>
            </div>
            <div class="fee-item sub">
              <span>{{ 'CONTRIBUTE.GST' | translate }} (18%)</span>
              <span>+ ₹{{ fees.gst | number:'1.2-2' }}</span>
            </div>
            <div class="fee-item total">
              <span>{{ 'CONTRIBUTE.TOTAL_PAYABLE' | translate }}</span>
              <span class="highlight">₹{{ fees.total | number:'1.2-2' }}</span>
            </div>
          </div>

          <!-- Message -->
          <div class="section">
            <h3>{{ 'CONTRIBUTE.ADD_MESSAGE' | translate }}</h3>
            <div class="form-group">
              <textarea 
                [(ngModel)]="contribution.message"
                name="message"
                class="form-control"
                rows="3"
                placeholder="{{ 'CONTRIBUTE.MESSAGE_PLACEHOLDER' | translate }}"
              ></textarea>
            </div>

            <label class="checkbox-label">
              <input 
                type="checkbox"
                [(ngModel)]="contribution.anonymous"
                name="anonymous"
              />
              {{ 'CONTRIBUTE.ANONYMOUS' | translate }}
            </label>
          </div>

          <!-- Error -->
          <div *ngIf="error" class="error-message">{{ error }}</div>

          <!-- Submit -->
          <button 
            type="submit"
            class="btn btn-primary btn-lg btn-block"
            [disabled]="!contributeForm.valid || processing || contribution.amount < 100"
          >
            <span *ngIf="!processing">
              {{ 'CONTRIBUTE.PAY' | translate }} ₹{{ (fees?.total ?? contribution.amount) | number }}
            </span>
            <span *ngIf="processing">{{ 'CONTRIBUTE.PROCESSING' | translate }}...</span>
          </button>

          <p class="secure-note">
            🔒 {{ 'CONTRIBUTE.SECURE_NOTE' | translate }}
          </p>
        </form>
      </div>

      <div class="error-message" *ngIf="!details && error">{{ error }}</div>

      <div class="loading" *ngIf="loading">
        {{ 'COMMON.LOADING' | translate }}...
      </div>
    </div>
  `,
  styles: [`
    .contribute-container {
      min-height: calc(100vh - 140px);
      padding: 2rem;
      background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    }

    .contribute-card {
      background: white;
      max-width: 550px;
      margin: 0 auto;
      border-radius: 16px;
      box-shadow: 0 10px 40px rgba(0,0,0,0.15);
      padding: 2rem;
    }

    .contribute-header {
      text-align: center;
      margin-bottom: 1.5rem;
    }

    .back-link {
      display: inline-block;
      color: #667eea;
      text-decoration: none;
      margin-bottom: 1rem;
    }

    .contribute-header h1 {
      color: #333;
      margin-bottom: 0.5rem;
    }

    .event-info {
      color: #666;
    }

    .item-progress {
      background: #f8f9fa;
      padding: 1rem;
      border-radius: 8px;
      margin-bottom: 1.5rem;
    }

    .progress-info {
      display: flex;
      justify-content: space-between;
      margin-bottom: 0.5rem;
      font-size: 0.9rem;
      color: #666;
    }

    .progress-bar {
      height: 8px;
      background: #e0e0e0;
      border-radius: 4px;
      overflow: hidden;
    }

    .progress-fill {
      height: 100%;
      background: linear-gradient(90deg, #667eea, #764ba2);
      border-radius: 4px;
    }

    .section {
      margin-bottom: 1.5rem;
      padding-bottom: 1.5rem;
      border-bottom: 1px solid #eee;
    }

    .section h3 {
      color: #333;
      font-size: 1.1rem;
      margin-bottom: 1rem;
    }

    .form-group {
      margin-bottom: 1rem;
    }

    .form-group label {
      display: block;
      margin-bottom: 0.5rem;
      color: #333;
      font-weight: 500;
    }

    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 1rem;
    }

    .form-control {
      width: 100%;
      padding: 0.875rem 1rem;
      border: 2px solid #e1e5eb;
      border-radius: 8px;
      font-size: 1rem;
      transition: border-color 0.3s ease;
      box-sizing: border-box;
    }

    .form-control:focus {
      outline: none;
      border-color: #667eea;
    }

    .preset-amounts {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 0.75rem;
      margin-bottom: 1rem;
    }

    .preset-btn {
      padding: 0.75rem;
      border: 2px solid #e1e5eb;
      border-radius: 8px;
      background: white;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
    }

    .preset-btn:hover {
      border-color: #667eea;
    }

    .preset-btn.selected {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      border-color: transparent;
    }

    .amount-input {
      position: relative;
    }

    .amount-input .currency {
      position: absolute;
      left: 1rem;
      top: 50%;
      transform: translateY(-50%);
      color: #666;
      font-size: 1.2rem;
      font-weight: 600;
    }

    .amount-input .form-control {
      padding-left: 2.5rem;
      font-size: 1.5rem;
      font-weight: 600;
    }

    .hint {
      color: #888;
      font-size: 0.85rem;
    }

    .fee-breakdown {
      background: #f8f9fa;
      padding: 1.25rem;
      border-radius: 12px;
      margin-bottom: 1.5rem;
    }

    .fee-breakdown h4 {
      color: #333;
      margin-bottom: 1rem;
      font-size: 1rem;
    }

    .fee-item {
      display: flex;
      justify-content: space-between;
      padding: 0.5rem 0;
    }

    .fee-item.sub {
      color: #888;
      font-size: 0.9rem;
    }

    .fee-item.total {
      border-top: 2px solid #ddd;
      margin-top: 0.5rem;
      padding-top: 0.75rem;
      font-weight: 600;
    }

    .fee-item .highlight {
      color: #667eea;
      font-size: 1.1rem;
    }

    .checkbox-label {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      color: #666;
      cursor: pointer;
    }

    .error-message {
      background: #fee;
      color: #c00;
      padding: 0.75rem;
      border-radius: 8px;
      margin-bottom: 1rem;
      text-align: center;
    }

    .btn {
      display: block;
      width: 100%;
      padding: 1rem;
      border: none;
      border-radius: 8px;
      font-size: 1.1rem;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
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

    .secure-note {
      text-align: center;
      color: #888;
      font-size: 0.85rem;
      margin-top: 1rem;
    }

    .loading {
      text-align: center;
      padding: 4rem;
      font-size: 1.2rem;
      color: #666;
    }

    @media (max-width: 480px) {
      .preset-amounts {
        grid-template-columns: repeat(2, 1fr);
      }

      .form-row {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class ContributeComponent implements OnInit {
  details: ContributionDetails | null = null;
  loading = true;
  processing = false;
  error = '';

  presetAmounts = [500, 1000, 2000, 5000];

  contributor = {
    name: '',
    email: '',
    phone: ''
  };

  contribution = {
    amount: 0,
    message: '',
    anonymous: false
  };

  fees: FeeBreakdown | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private apiService: ApiService,
    private razorpayService: RazorpayService,
    private translate: TranslateService
  ) {}

  ngOnInit(): void {
    const eventId = this.route.snapshot.paramMap.get('eventId');
    const itemId = this.route.snapshot.paramMap.get('itemId');

    if (eventId) {
      this.loadDetails(eventId, itemId || undefined);
    }
  }

  loadDetails(eventId: string, itemId?: string): void {
    const url = itemId 
      ? `/events/${eventId}/items/${itemId}/contribute-details`
      : `/events/${eventId}/contribute-details`;

    this.apiService.get<{ data: ContributionDetails }>(url).subscribe({
      next: (response) => {
        this.details = response.data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load event details';
        this.loading = false;
      }
    });
  }

  get progressPercent(): number {
    if (!this.details?.targetAmount) return 0;
    return Math.min((this.details.collectedAmount || 0) / this.details.targetAmount * 100, 100);
  }

  setAmount(amount: number): void {
    this.contribution.amount = amount;
    this.calculateFees();
  }

  calculateFees(): void {
    const amount = this.contribution.amount;
    if (amount < 100) {
      this.fees = null;
      return;
    }

    const paise = (value: number) => Math.round(value * 100) / 100;
    const platformFee = paise(amount * 0.025); // 2.5%
    const gatewayFee = paise(amount * 0.02);   // 2%
    const gst = paise((platformFee + gatewayFee) * 0.18); // 18% GST on fees
    const totalFees = platformFee + gatewayFee + gst;

    this.fees = {
      contributionAmount: amount,
      platformFee,
      gatewayFee,
      gst,
      totalFees,
      total: paise(amount + totalFees)
    };
  }

  processPayment(): void {
    if (!this.details || this.contribution.amount < 100) return;

    this.processing = true;
    this.error = '';

    // Create payment order
    const orderPayload = {
      eventId: this.details.eventId,
      itemId: this.details.itemId,
      amount: this.contribution.amount,
      contributorName: this.contributor.name,
      contributorEmail: this.contributor.email,
      contributorPhone: this.contributor.phone,
      message: this.contribution.message,
      anonymous: this.contribution.anonymous
    };

    this.apiService.post<{ data: PaymentOrder }>('/payments/orders', orderPayload)
      .subscribe({
        next: (response) => this.openRazorpay(response.data),
        error: (err) => {
          this.error = err.error?.message || 'Failed to create payment order';
          this.processing = false;
        }
      });
  }

  openRazorpay(order: PaymentOrder): void {
    const options: RazorpayOptions = {
      key: order.keyId,
      amount: order.amountInPaise,
      currency: 'INR',
      name: 'Wish2Gift',
      description: this.details?.itemName || this.details?.eventName || 'Gift Contribution',
      order_id: order.razorpayOrderId,
      prefill: {
        name: this.contributor.name,
        email: this.contributor.email,
        contact: this.contributor.phone
      },
      theme: {
        color: '#667eea'
      },
      handler: (response) => {
        this.verifyPayment(response);
      },
      modal: {
        ondismiss: () => {
          this.processing = false;
        }
      }
    };

    this.razorpayService.openWithOptions(options);
  }

  verifyPayment(razorpayResponse: RazorpayResponse): void {
    const verifyPayload = {
      razorpayPaymentId: razorpayResponse.razorpay_payment_id,
      razorpayOrderId: razorpayResponse.razorpay_order_id,
      razorpaySignature: razorpayResponse.razorpay_signature
    };

    this.apiService.post('/payments/verify', verifyPayload).subscribe({
      next: () => {
        this.router.navigate(['/contribution-success'], {
          queryParams: {
            eventId: this.details?.eventId,
            amount: this.contribution.amount
          }
        });
      },
      error: (err) => {
        this.error = err.error?.message || 'Payment verification failed';
        this.processing = false;
      }
    });
  }
}
