import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { ApiService } from '../../core/services/api.service';

interface WishlistItemForm {
  itemName: string;
  itemNameHi: string;
  description: string;
  descriptionHi: string;
  targetAmount: number;
  itemType: string;
}

@Component({
  selector: 'app-create-event',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, TranslateModule],
  template: `
    <div class="create-event-container">
      <div class="form-card">
        <div class="form-header">
          <h1>{{ 'CREATE_EVENT.TITLE' | translate }}</h1>
          <p>{{ 'CREATE_EVENT.SUBTITLE' | translate }}</p>
        </div>

        <!-- Step Indicator -->
        <div class="step-indicator">
          <div class="step" [class.active]="currentStep >= 1" [class.completed]="currentStep > 1">
            <span class="step-number">1</span>
            <span class="step-label">{{ 'CREATE_EVENT.STEP_DETAILS' | translate }}</span>
          </div>
          <div class="step-line" [class.active]="currentStep > 1"></div>
          <div class="step" [class.active]="currentStep >= 2" [class.completed]="currentStep > 2">
            <span class="step-number">2</span>
            <span class="step-label">{{ 'CREATE_EVENT.STEP_WISHLIST' | translate }}</span>
          </div>
          <div class="step-line" [class.active]="currentStep > 2"></div>
          <div class="step" [class.active]="currentStep >= 3">
            <span class="step-number">3</span>
            <span class="step-label">{{ 'CREATE_EVENT.STEP_REVIEW' | translate }}</span>
          </div>
        </div>

        <!-- Step 1: Event Details -->
        <form *ngIf="currentStep === 1" (ngSubmit)="nextStep()" #detailsForm="ngForm">
          <div class="form-group">
            <label>{{ 'CREATE_EVENT.EVENT_TYPE' | translate }} *</label>
            <select [(ngModel)]="event.eventType" name="eventType" required class="form-control">
              <option value="">{{ 'CREATE_EVENT.SELECT_TYPE' | translate }}</option>
              <option value="WEDDING">💒 {{ 'EVENT_TYPES.WEDDING' | translate }}</option>
              <option value="ENGAGEMENT">💍 {{ 'EVENT_TYPES.ENGAGEMENT' | translate }}</option>
              <option value="BIRTHDAY">🎂 {{ 'EVENT_TYPES.BIRTHDAY' | translate }}</option>
              <option value="ANNIVERSARY">💑 {{ 'EVENT_TYPES.ANNIVERSARY' | translate }}</option>
              <option value="BABY_SHOWER">👶 {{ 'EVENT_TYPES.BABY_SHOWER' | translate }}</option>
              <option value="HOUSEWARMING">🏠 {{ 'EVENT_TYPES.HOUSEWARMING' | translate }}</option>
              <option value="OTHER">🎉 {{ 'EVENT_TYPES.OTHER' | translate }}</option>
            </select>
          </div>

          <div class="form-group">
            <label>{{ 'CREATE_EVENT.EVENT_NAME' | translate }} (English) *</label>
            <input 
              type="text" 
              [(ngModel)]="event.title"
              name="title"
              required
              class="form-control"
              placeholder="{{ 'CREATE_EVENT.EVENT_NAME_PLACEHOLDER' | translate }}"
            />
          </div>

          <div class="form-group">
            <label>{{ 'CREATE_EVENT.EVENT_NAME' | translate }} (हिंदी)</label>
            <input 
              type="text" 
              [(ngModel)]="event.titleHindi"
              name="titleHindi"
              class="form-control"
              placeholder="उदा: राहुल और प्रिया की शादी"
            />
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>{{ 'CREATE_EVENT.EVENT_DATE' | translate }} *</label>
              <input 
                type="date" 
                [(ngModel)]="event.eventDate"
                name="eventDate"
                required
                [min]="today"
                class="form-control"
              />
            </div>

            <div class="form-group">
              <label>{{ 'CREATE_EVENT.VENUE' | translate }}</label>
              <input 
                type="text" 
                [(ngModel)]="event.venueName"
                name="venueName"
                class="form-control"
                placeholder="{{ 'CREATE_EVENT.VENUE_PLACEHOLDER' | translate }}"
              />
            </div>
          </div>

          <div class="form-group">
            <label>{{ 'CREATE_EVENT.DESCRIPTION' | translate }} (English)</label>
            <textarea 
              [(ngModel)]="event.description"
              name="description"
              class="form-control"
              rows="3"
              placeholder="{{ 'CREATE_EVENT.DESCRIPTION_PLACEHOLDER' | translate }}"
            ></textarea>
          </div>

          <div class="form-group">
            <label>{{ 'CREATE_EVENT.DESCRIPTION' | translate }} (हिंदी)</label>
            <textarea 
              [(ngModel)]="event.descriptionHindi"
              name="descriptionHindi"
              class="form-control"
              rows="3"
              placeholder="अपने मेहमानों के लिए एक संदेश लिखें..."
            ></textarea>
          </div>

          <div class="form-actions">
            <a routerLink="/dashboard" class="btn btn-outline">{{ 'COMMON.CANCEL' | translate }}</a>
            <button type="submit" class="btn btn-primary" [disabled]="!detailsForm.valid || event.eventDate < today">
              {{ 'COMMON.NEXT' | translate }} →
            </button>
          </div>
        </form>

        <!-- Step 2: Wishlist -->
        <div *ngIf="currentStep === 2" class="wishlist-step">
          <div class="wishlist-header">
            <h3>{{ 'CREATE_EVENT.ADD_WISHLIST_ITEMS' | translate }}</h3>
            <p>{{ 'CREATE_EVENT.WISHLIST_HINT' | translate }}</p>
          </div>

          <!-- Existing Items -->
          <div class="wishlist-items" *ngIf="wishlistItems.length > 0">
            <div *ngFor="let item of wishlistItems; let i = index" class="wishlist-item-card">
              <div class="item-info">
                <span class="item-type-badge">{{ item.itemType }}</span>
                <h4>{{ item.itemName }}</h4>
                <p>₹{{ item.targetAmount | number }}</p>
              </div>
              <button type="button" class="btn-remove" (click)="removeItem(i)">✕</button>
            </div>
          </div>

          <!-- Add New Item Form -->
          <div class="add-item-form">
            <h4>{{ 'CREATE_EVENT.ADD_NEW_ITEM' | translate }}</h4>
            
            <div class="form-group">
              <label>{{ 'CREATE_EVENT.ITEM_TYPE' | translate }} *</label>
              <select [(ngModel)]="newItem.itemType" class="form-control">
                <option value="CASH_FUND">💵 {{ 'ITEM_TYPES.CASH_FUND' | translate }}</option>
                <option value="GIFT_ITEM">🎁 {{ 'ITEM_TYPES.GIFT_ITEM' | translate }}</option>
                <option value="EXPERIENCE">✈️ {{ 'ITEM_TYPES.EXPERIENCE' | translate }}</option>
                <option value="CHARITY">❤️ {{ 'ITEM_TYPES.CHARITY' | translate }}</option>
              </select>
            </div>

            <div class="form-group">
              <label>{{ 'CREATE_EVENT.ITEM_NAME' | translate }} (English) *</label>
              <input 
                type="text" 
                [(ngModel)]="newItem.itemName"
                class="form-control"
                placeholder="{{ 'CREATE_EVENT.ITEM_NAME_PLACEHOLDER' | translate }}"
              />
            </div>

            <div class="form-group">
              <label>{{ 'CREATE_EVENT.ITEM_NAME' | translate }} (हिंदी)</label>
              <input 
                type="text" 
                [(ngModel)]="newItem.itemNameHi"
                class="form-control"
                placeholder="उदा: हनीमून ट्रिप"
              />
            </div>

            <div class="form-group">
              <label>{{ 'CREATE_EVENT.TARGET_AMOUNT' | translate }} (₹) *</label>
              <input 
                type="number" 
                [(ngModel)]="newItem.targetAmount"
                class="form-control"
                min="100"
                placeholder="50000"
              />
            </div>

            <div class="form-group">
              <label>{{ 'CREATE_EVENT.ITEM_DESCRIPTION' | translate }}</label>
              <textarea 
                [(ngModel)]="newItem.description"
                class="form-control"
                rows="2"
                placeholder="{{ 'CREATE_EVENT.ITEM_DESC_PLACEHOLDER' | translate }}"
              ></textarea>
            </div>

            <button 
              type="button" 
              class="btn btn-secondary"
              (click)="addItem()"
              [disabled]="!newItem.itemName || !(newItem.targetAmount >= 100)"
            >
              + {{ 'CREATE_EVENT.ADD_ITEM' | translate }}
            </button>
          </div>

          <div class="form-actions">
            <button type="button" class="btn btn-outline" (click)="prevStep()">
              ← {{ 'COMMON.BACK' | translate }}
            </button>
            <button type="button" class="btn btn-primary" (click)="nextStep()">
              {{ 'COMMON.NEXT' | translate }} →
            </button>
          </div>
        </div>

        <!-- Step 3: Review -->
        <div *ngIf="currentStep === 3" class="review-step">
          <div class="review-section">
            <h3>{{ 'CREATE_EVENT.REVIEW_DETAILS' | translate }}</h3>
            
            <div class="review-card">
              <div class="review-item">
                <span class="label">{{ 'CREATE_EVENT.EVENT_TYPE' | translate }}</span>
                <span class="value">{{ event.eventType }}</span>
              </div>
              <div class="review-item">
                <span class="label">{{ 'CREATE_EVENT.EVENT_NAME' | translate }}</span>
                <span class="value">{{ event.title }}</span>
              </div>
              <div class="review-item">
                <span class="label">{{ 'CREATE_EVENT.EVENT_DATE' | translate }}</span>
                <span class="value">{{ event.eventDate | date:'fullDate' }}</span>
              </div>
              <div class="review-item" *ngIf="event.venueName">
                <span class="label">{{ 'CREATE_EVENT.VENUE' | translate }}</span>
                <span class="value">{{ event.venueName }}</span>
              </div>
            </div>

            <h4>{{ 'CREATE_EVENT.WISHLIST_SUMMARY' | translate }}</h4>
            <div class="wishlist-summary">
              <div *ngFor="let item of wishlistItems" class="summary-item">
                <span>{{ item.itemName }}</span>
                <span>₹{{ item.targetAmount | number }}</span>
              </div>
              <div class="summary-total">
                <span>{{ 'CREATE_EVENT.TOTAL_TARGET' | translate }}</span>
                <span>₹{{ totalTarget | number }}</span>
              </div>
            </div>
          </div>

          <div *ngIf="error" class="error-message">{{ error }}</div>

          <div class="form-actions">
            <button type="button" class="btn btn-outline" (click)="prevStep()">
              ← {{ 'COMMON.BACK' | translate }}
            </button>
            <button 
              type="button" 
              class="btn btn-primary"
              (click)="createEvent()"
              [disabled]="creating"
            >
              <span *ngIf="!creating">{{ 'CREATE_EVENT.CREATE_EVENT' | translate }}</span>
              <span *ngIf="creating">{{ 'COMMON.CREATING' | translate }}...</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .create-event-container {
      min-height: calc(100vh - 140px);
      padding: 2rem;
      background: #f5f7fa;
    }

    .form-card {
      background: white;
      max-width: 700px;
      margin: 0 auto;
      border-radius: 16px;
      box-shadow: 0 10px 40px rgba(0,0,0,0.1);
      padding: 2rem;
    }

    .form-header {
      text-align: center;
      margin-bottom: 2rem;
    }

    .form-header h1 {
      color: #333;
      margin-bottom: 0.5rem;
    }

    .form-header p {
      color: #666;
    }

    .step-indicator {
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 2rem;
    }

    .step {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 0.5rem;
    }

    .step-number {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      background: #e0e0e0;
      color: #999;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: 600;
      transition: all 0.3s ease;
    }

    .step.active .step-number {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .step.completed .step-number {
      background: #4caf50;
      color: white;
    }

    .step-label {
      font-size: 0.8rem;
      color: #999;
    }

    .step.active .step-label {
      color: #667eea;
    }

    .step-line {
      width: 60px;
      height: 2px;
      background: #e0e0e0;
      margin: 0 1rem;
    }

    .step-line.active {
      background: #667eea;
    }

    .form-group {
      margin-bottom: 1.25rem;
    }

    .form-group label {
      display: block;
      margin-bottom: 0.5rem;
      color: #333;
      font-weight: 500;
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

    select.form-control {
      cursor: pointer;
    }

    textarea.form-control {
      resize: vertical;
    }

    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 1rem;
    }

    .form-actions {
      display: flex;
      justify-content: space-between;
      margin-top: 2rem;
      padding-top: 1.5rem;
      border-top: 1px solid #eee;
    }

    .btn {
      padding: 0.875rem 1.5rem;
      border-radius: 8px;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
      text-decoration: none;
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
      background: white;
      border: 2px solid #667eea;
      color: #667eea;
    }

    .btn-secondary {
      background: #f0f0f0;
      color: #333;
    }

    .btn-secondary:hover:not(:disabled) {
      background: #e0e0e0;
    }

    /* Wishlist Step Styles */
    .wishlist-header {
      margin-bottom: 1.5rem;
    }

    .wishlist-header h3 {
      color: #333;
      margin-bottom: 0.25rem;
    }

    .wishlist-header p {
      color: #666;
      font-size: 0.9rem;
    }

    .wishlist-items {
      margin-bottom: 2rem;
    }

    .wishlist-item-card {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 1rem;
      background: #f8f9fa;
      border-radius: 8px;
      margin-bottom: 0.75rem;
    }

    .item-type-badge {
      display: inline-block;
      background: #e3f2fd;
      color: #1565c0;
      padding: 0.2rem 0.5rem;
      border-radius: 4px;
      font-size: 0.75rem;
      margin-bottom: 0.25rem;
    }

    .item-info h4 {
      margin: 0;
      color: #333;
    }

    .item-info p {
      margin: 0;
      color: #667eea;
      font-weight: 600;
    }

    .btn-remove {
      background: #fee;
      color: #c00;
      border: none;
      width: 30px;
      height: 30px;
      border-radius: 50%;
      cursor: pointer;
    }

    .add-item-form {
      background: #f8f9fa;
      padding: 1.5rem;
      border-radius: 12px;
      margin-bottom: 1.5rem;
    }

    .add-item-form h4 {
      color: #333;
      margin-bottom: 1rem;
    }

    /* Review Step Styles */
    .review-section h3 {
      color: #333;
      margin-bottom: 1rem;
    }

    .review-card {
      background: #f8f9fa;
      padding: 1.5rem;
      border-radius: 12px;
      margin-bottom: 1.5rem;
    }

    .review-item {
      display: flex;
      justify-content: space-between;
      padding: 0.5rem 0;
      border-bottom: 1px solid #eee;
    }

    .review-item:last-child {
      border-bottom: none;
    }

    .review-item .label {
      color: #666;
    }

    .review-item .value {
      color: #333;
      font-weight: 500;
    }

    .wishlist-summary {
      background: #f8f9fa;
      padding: 1rem;
      border-radius: 8px;
    }

    .summary-item {
      display: flex;
      justify-content: space-between;
      padding: 0.5rem 0;
    }

    .summary-total {
      display: flex;
      justify-content: space-between;
      padding-top: 0.75rem;
      margin-top: 0.75rem;
      border-top: 2px solid #ddd;
      font-weight: 700;
      color: #667eea;
    }

    .error-message {
      background: #fee;
      color: #c00;
      padding: 0.75rem;
      border-radius: 8px;
      margin-bottom: 1rem;
    }

    @media (max-width: 600px) {
      .form-row {
        grid-template-columns: 1fr;
      }

      .step-indicator {
        flex-wrap: wrap;
      }

      .step-line {
        display: none;
      }
    }
  `]
})
export class CreateEventComponent {
  currentStep = 1;
  today = new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10);
  creating = false;
  error = '';

  event = {
    eventType: '',
    title: '',
    titleHindi: '',
    eventDate: '',
    venueName: '',
    description: '',
    descriptionHindi: ''
  };

  wishlistItems: WishlistItemForm[] = [];

  newItem: WishlistItemForm = {
    itemName: '',
    itemNameHi: '',
    description: '',
    descriptionHi: '',
    targetAmount: 0,
    itemType: 'CASH_FUND'
  };

  constructor(
    private apiService: ApiService,
    private router: Router
  ) {}

  get totalTarget(): number {
    return this.wishlistItems.reduce((sum, item) => sum + (item.targetAmount || 0), 0);
  }

  nextStep(): void {
    if (this.currentStep < 3) {
      this.currentStep++;
    }
  }

  prevStep(): void {
    if (this.currentStep > 1) {
      this.currentStep--;
    }
  }

  addItem(): void {
    if (this.newItem.itemName && this.newItem.targetAmount >= 100) {
      this.wishlistItems.push({ ...this.newItem });
      this.newItem = {
        itemName: '',
        itemNameHi: '',
        description: '',
        descriptionHi: '',
        targetAmount: 0,
        itemType: 'CASH_FUND'
      };
    }
  }

  removeItem(index: number): void {
    this.wishlistItems.splice(index, 1);
  }

  createEvent(): void {
    this.creating = true;
    this.error = '';

    const payload = {
      ...this.event,
      wishlistItems: this.wishlistItems
    };

    this.apiService.post('/events', payload).subscribe({
      next: (response: any) => {
        this.router.navigate(['/events', response.data.id]);
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to create event. Please try again.';
        this.creating = false;
      }
    });
  }
}
