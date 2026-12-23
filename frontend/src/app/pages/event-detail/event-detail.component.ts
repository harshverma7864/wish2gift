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
      <div class="event-hero" [style.backgroundImage]="'url(' + (event.coverImageUrl || defaultCover) + ')'">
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
  `,
  styles: [`
    .event-detail-container {
      min-height: 100vh;
    }

    .event-hero {
      height: 400px;
      background-size: cover;
      background-position: center;
      position: relative;
    }

    .hero-overlay {
      position: absolute;
      inset: 0;
      background: linear-gradient(to top, rgba(0,0,0,0.8), rgba(0,0,0,0.3));
      display: flex;
      flex-direction: column;
      justify-content: flex-end;
      padding: 2rem;
      color: white;
    }

    .event-badge {
      display: inline-block;
      background: rgba(255,255,255,0.2);
      padding: 0.5rem 1rem;
      border-radius: 20px;
      font-size: 0.9rem;
      margin-bottom: 1rem;
      width: fit-content;
    }

    .hero-overlay h1 {
      font-size: 2.5rem;
      margin-bottom: 0.5rem;
    }

    .event-host {
      font-size: 1.1rem;
      opacity: 0.9;
      margin-bottom: 1rem;
    }

    .event-meta {
      display: flex;
      gap: 2rem;
      opacity: 0.85;
    }

    .progress-section {
      padding: 0 2rem;
      margin-top: -50px;
      position: relative;
      z-index: 10;
    }

    .progress-card {
      background: white;
      padding: 2rem;
      border-radius: 16px;
      box-shadow: 0 10px 40px rgba(0,0,0,0.15);
      max-width: 600px;
      margin: 0 auto;
    }

    .progress-info {
      display: flex;
      justify-content: space-between;
      align-items: flex-end;
      margin-bottom: 1rem;
    }

    .collected .amount {
      font-size: 2rem;
      font-weight: 700;
      color: #667eea;
    }

    .collected .label {
      display: block;
      color: #666;
      font-size: 0.9rem;
    }

    .target {
      color: #888;
    }

    .progress-bar {
      height: 12px;
      background: #e0e0e0;
      border-radius: 6px;
      overflow: hidden;
      margin-bottom: 0.75rem;
    }

    .progress-bar.small {
      height: 6px;
    }

    .progress-fill {
      height: 100%;
      background: linear-gradient(90deg, #667eea, #764ba2);
      border-radius: 6px;
      transition: width 0.5s ease;
    }

    .progress-stats {
      display: flex;
      justify-content: space-between;
      color: #666;
      font-size: 0.9rem;
    }

    .description-section {
      max-width: 800px;
      margin: 3rem auto;
      padding: 0 2rem;
    }

    .description-section h2 {
      color: #333;
      margin-bottom: 1rem;
    }

    .description-section p {
      color: #555;
      line-height: 1.8;
    }

    .wishlist-section {
      max-width: 1200px;
      margin: 0 auto;
      padding: 2rem;
    }

    .wishlist-section h2 {
      color: #333;
      margin-bottom: 2rem;
      text-align: center;
    }

    .wishlist-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
      gap: 1.5rem;
    }

    .wishlist-card {
      background: white;
      border-radius: 12px;
      overflow: hidden;
      box-shadow: 0 2px 15px rgba(0,0,0,0.08);
      transition: transform 0.3s ease;
    }

    .wishlist-card:hover {
      transform: translateY(-5px);
    }

    .item-image {
      height: 180px;
      overflow: hidden;
    }

    .item-image img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .item-image.placeholder {
      background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 4rem;
    }

    .item-content {
      padding: 1.5rem;
    }

    .item-type {
      display: inline-block;
      background: #f0f0f0;
      color: #666;
      padding: 0.25rem 0.75rem;
      border-radius: 12px;
      font-size: 0.75rem;
      text-transform: uppercase;
      margin-bottom: 0.5rem;
    }

    .item-content h3 {
      color: #333;
      margin-bottom: 0.5rem;
    }

    .item-content p {
      color: #666;
      font-size: 0.9rem;
      margin-bottom: 1rem;
      line-height: 1.5;
    }

    .item-progress {
      margin-bottom: 1rem;
    }

    .progress-text {
      display: flex;
      justify-content: space-between;
      font-size: 0.85rem;
      color: #666;
      margin-top: 0.5rem;
    }

    .btn {
      display: inline-block;
      padding: 0.75rem 1.5rem;
      border-radius: 8px;
      text-decoration: none;
      font-weight: 600;
      text-align: center;
      transition: all 0.3s ease;
      border: none;
      cursor: pointer;
    }

    .btn-contribute {
      width: 100%;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .btn-contribute:hover {
      transform: translateY(-2px);
      box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
    }

    .btn-primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .general-contribution {
      margin-top: 2rem;
    }

    .general-card {
      display: flex;
      align-items: center;
      gap: 1.5rem;
      background: linear-gradient(135deg, #fff9c4 0%, #fff59d 100%);
      padding: 2rem;
      border-radius: 16px;
    }

    .general-icon {
      font-size: 3rem;
    }

    .general-content {
      flex: 1;
    }

    .general-content h3 {
      color: #333;
      margin-bottom: 0.25rem;
    }

    .general-content p {
      color: #666;
    }

    .share-section {
      text-align: center;
      padding: 3rem 2rem;
      background: #f8f9fa;
    }

    .share-section h3 {
      color: #333;
      margin-bottom: 1.5rem;
    }

    .share-buttons {
      display: flex;
      justify-content: center;
      gap: 1rem;
      flex-wrap: wrap;
    }

    .share-btn {
      padding: 0.75rem 1.5rem;
      border-radius: 8px;
      border: none;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
    }

    .share-btn.whatsapp {
      background: #25d366;
      color: white;
    }

    .share-btn.copy {
      background: white;
      border: 2px solid #667eea;
      color: #667eea;
    }

    .share-hint {
      color: #4caf50;
      margin-top: 1rem;
    }

    .loading, .error {
      text-align: center;
      padding: 4rem;
      font-size: 1.2rem;
    }

    .error {
      color: #c00;
    }

    .defaultCover {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }

    @media (max-width: 768px) {
      .hero-overlay h1 {
        font-size: 1.75rem;
      }

      .event-meta {
        flex-direction: column;
        gap: 0.5rem;
      }

      .general-card {
        flex-direction: column;
        text-align: center;
      }
    }
  `]
})
export class EventDetailComponent implements OnInit {
  event: Event | null = null;
  guests: any = null;
  loading = true;
  error = '';
  linkCopied = false;
  defaultCover = 'https://images.unsplash.com/photo-1519741497674-611481863552?w=1200';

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
