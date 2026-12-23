import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

interface WishlistItem {
  id: string;
  itemName: string;
  itemNameHi: string;
  description: string;
  descriptionHi: string;
  targetAmount: number;
  collectedAmount: number;
  itemType: string;
  imageUrl?: string;
  contributors: number;
}

interface Event {
  id: string;
  eventName: string;
  eventNameHi: string;
  eventType: string;
  eventDate: string;
  venue: string;
  description: string;
  descriptionHi: string;
  coverImageUrl: string;
  hostName: string;
  totalCollected: number;
  totalTarget: number;
  guestCount: number;
  wishlistItems: WishlistItem[];
}

@Component({
  selector: 'app-event-detail',
  standalone: true,
  imports: [CommonModule, RouterModule, TranslateModule],
  template: `
    <div class="event-detail-container" *ngIf="event">
      <!-- Hero Section -->
      <div class="event-hero" [style.backgroundImage]="event.coverImageUrl ? 'url(' + event.coverImageUrl + ')' : null">
        <div class="hero-overlay">
          <div class="event-badge">{{ getEventTypeIcon(event.eventType) }} {{ event.eventType }}</div>
          <h1>{{ event.eventName }}</h1>
          <p class="event-host">{{ 'EVENT.HOSTED_BY' | translate }} {{ event.hostName }}</p>
          <div class="event-meta">
            <span>📅 {{ event.eventDate | date:'fullDate' }}</span>
            <span *ngIf="event.venue">📍 {{ event.venue }}</span>
          </div>
        </div>
      </div>

      <!-- Progress Section -->
      <div class="progress-section">
        <div class="progress-card">
          <div class="progress-info">
            <div class="collected">
              <span class="amount">₹{{ event.totalCollected | number }}</span>
              <span class="label">{{ 'EVENT.COLLECTED' | translate }}</span>
            </div>
            <div class="target">
              {{ 'EVENT.OF' | translate }} ₹{{ event.totalTarget | number }} {{ 'EVENT.TARGET' | translate }}
            </div>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" [style.width.%]="progressPercent"></div>
          </div>
          <div class="progress-stats">
            <span>{{ progressPercent | number:'1.0-0' }}% {{ 'EVENT.FUNDED' | translate }}</span>
            <span>{{ 'EVENT.CONTRIBUTORS' | translate }}: {{ event.guestCount }}</span>
          </div>
        </div>
      </div>

      <!-- Description -->
      <div class="description-section" *ngIf="event.description">
        <h2>{{ 'EVENT.ABOUT' | translate }}</h2>
        <p>{{ event.description }}</p>
      </div>

      <!-- Wishlist Section -->
      <div class="wishlist-section">
        <h2>{{ 'EVENT.WISHLIST' | translate }}</h2>
        
        <div class="wishlist-grid">
          <div *ngFor="let item of event.wishlistItems" class="wishlist-card">
            <div class="item-image" *ngIf="item.imageUrl">
              <img [src]="item.imageUrl" [alt]="item.itemName" />
            </div>
            <div class="item-image placeholder" *ngIf="!item.imageUrl">
              {{ getItemTypeIcon(item.itemType) }}
            </div>
            
            <div class="item-content">
              <span class="item-type">{{ item.itemType }}</span>
              <h3>{{ item.itemName }}</h3>
              <p *ngIf="item.description">{{ item.description }}</p>
              
              <div class="item-progress">
                <div class="progress-bar small">
                  <div class="progress-fill" [style.width.%]="getItemProgress(item)"></div>
                </div>
                <div class="progress-text">
                  <span>₹{{ item.collectedAmount | number }} / ₹{{ item.targetAmount | number }}</span>
                  <span>{{ 'EVENT.GIFTS' | translate }}: {{ item.contributors }}</span>
                </div>
              </div>

              <a [routerLink]="['/contribute', event.id, item.id]" class="btn btn-contribute">
                {{ 'EVENT.CONTRIBUTE' | translate }}
              </a>
            </div>
          </div>
        </div>

        <!-- General Contribution -->
        <div class="general-contribution">
          <div class="general-card">
            <div class="general-icon">🎁</div>
            <div class="general-content">
              <h3>{{ 'EVENT.GENERAL_GIFT' | translate }}</h3>
              <p>{{ 'EVENT.GENERAL_GIFT_DESC' | translate }}</p>
            </div>
            <a [routerLink]="['/contribute', event.id]" class="btn btn-primary">
              {{ 'EVENT.GIVE_GIFT' | translate }}
            </a>
          </div>
        </div>
      </div>

      <div class="share-section">
        <a [routerLink]="['/rsvp', event.id]" class="btn btn-primary">RSVP</a>
      </div>

      <!-- Host only: the server refuses everyone else -->
      <div class="description-section" *ngIf="guests">
        <h2>Guest replies ({{ guests.rsvps.length }})</h2>
        <p *ngIf="!guests.rsvps.length">No replies yet.</p>
        <p *ngFor="let r of guests.rsvps">
          <strong>{{ r.guestName }}</strong> · {{ r.status }} · {{ r.guestCount }} guest(s) · {{ r.email }}
          <span *ngIf="r.phone"> · {{ r.phone }}</span>
          <span *ngIf="r.message"><br>“{{ r.message }}”</span>
        </p>
        <h2>Gifts received ({{ guests.gifts.length }})</h2>
        <p *ngIf="!guests.gifts.length">No gifts yet.</p>
        <p *ngFor="let g of guests.gifts">
          <strong>{{ g.guestName }}</strong> · ₹{{ g.amount | number }}
          <span *ngIf="g.anonymous"> · asked to stay anonymous</span>
          <span *ngIf="g.message"><br>“{{ g.message }}”</span>
        </p>
      </div>

      <!-- Share Section -->
      <div class="share-section">
        <h3>{{ 'EVENT.SHARE_EVENT' | translate }}</h3>
        <div class="share-buttons">
          <button class="share-btn whatsapp" (click)="shareWhatsApp()">
            📱 WhatsApp
          </button>
          <button class="share-btn copy" (click)="copyLink()">
            🔗 {{ 'EVENT.COPY_LINK' | translate }}
          </button>
        </div>
        <p class="share-hint" *ngIf="linkCopied">✓ {{ 'EVENT.LINK_COPIED' | translate }}</p>
      </div>
    </div>

    <div class="loading" *ngIf="loading">
      {{ 'COMMON.LOADING' | translate }}...
    </div>

    <div class="error" *ngIf="error">
      {{ error }}
    </div>
  `
})
export class EventDetailComponent implements OnInit {
  event: Event | null = null;
  guests: any = null;
  loading = true;
  error = '';
  linkCopied = false;

  constructor(
    private route: ActivatedRoute,
    private apiService: ApiService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const eventId = this.route.snapshot.paramMap.get('id');
    if (eventId) {
      this.loadEvent(eventId);
      if (this.authService.isLoggedIn()) {
        this.apiService.get<any>(`/events/${eventId}/guests`).subscribe({
          next: (response) => this.guests = response.data,
          error: () => this.guests = null
        });
      }
    }
  }

  loadEvent(eventId: string): void {
    this.apiService.get<{ data: Event }>(`/events/${eventId}`).subscribe({
      next: (response) => {
        this.event = response.data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Event not found';
        this.loading = false;
      }
    });
  }

  get progressPercent(): number {
    if (!this.event || !this.event.totalTarget) return 0;
    return Math.min((this.event.totalCollected / this.event.totalTarget) * 100, 100);
  }

  getItemProgress(item: WishlistItem): number {
    if (!item.targetAmount) return 0;
    return Math.min((item.collectedAmount / item.targetAmount) * 100, 100);
  }

  getEventTypeIcon(type: string): string {
    const icons: Record<string, string> = {
      'WEDDING': '💒',
      'BIRTHDAY': '🎂',
      'ANNIVERSARY': '💑',
      'BABY_SHOWER': '👶',
      'HOUSEWARMING': '🏠',
      'ENGAGEMENT': '💍',
      'OTHER': '🎉'
    };
    return icons[type] || '🎉';
  }

  getItemTypeIcon(type: string): string {
    const icons: Record<string, string> = {
      'CASH_FUND': '💵',
      'GIFT_ITEM': '🎁',
      'EXPERIENCE': '✈️',
      'CHARITY': '❤️'
    };
    return icons[type] || '🎁';
  }

  shareWhatsApp(): void {
    const text = `Check out this gift registry: ${this.event?.eventName}`;
    const url = window.location.href;
    window.open(`https://wa.me/?text=${encodeURIComponent(text + ' ' + url)}`, '_blank');
  }

  copyLink(): void {
    navigator.clipboard.writeText(window.location.href).then(() => {
      this.linkCopied = true;
      setTimeout(() => this.linkCopied = false, 3000);
    });
  }
}
