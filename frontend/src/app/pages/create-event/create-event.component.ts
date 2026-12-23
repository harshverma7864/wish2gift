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
  `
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
