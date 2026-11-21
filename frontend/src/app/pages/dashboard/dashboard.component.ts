import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

interface Event {
  id: string;
  eventName: string;
  eventType: string;
  eventDate: string;
  totalCollected: number;
  guestCount: number;
  status: string;
}

interface DashboardStats {
  totalEvents: number;
  totalCollected: number;
  totalGuests: number;
  pendingPayouts: number;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, TranslateModule],
  template: `
    <div class="dashboard-container">
      <div class="dashboard-header">
        <div class="welcome-section">
          <h1>{{ 'DASHBOARD.WELCOME' | translate }}, {{ userName }}! 👋</h1>
          <p>{{ 'DASHBOARD.SUBTITLE' | translate }}</p>
        </div>
        <a routerLink="/events/create" class="btn btn-primary">
          + {{ 'DASHBOARD.CREATE_EVENT' | translate }}
        </a>
      </div>

      <!-- Stats Cards -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon">🎉</div>
          <div class="stat-info">
            <h3>{{ stats.totalEvents }}</h3>
            <p>{{ 'DASHBOARD.TOTAL_EVENTS' | translate }}</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">💰</div>
          <div class="stat-info">
            <h3>₹{{ stats.totalCollected | number }}</h3>
            <p>{{ 'DASHBOARD.TOTAL_COLLECTED' | translate }}</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">👥</div>
          <div class="stat-info">
            <h3>{{ stats.totalGuests }}</h3>
            <p>{{ 'DASHBOARD.TOTAL_GUESTS' | translate }}</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">📤</div>
          <div class="stat-info">
            <h3>₹{{ stats.pendingPayouts | number }}</h3>
            <p>{{ 'DASHBOARD.PENDING_PAYOUTS' | translate }}</p>
          </div>
        </div>
      </div>

      <!-- Events Section -->
      <div class="events-section">
        <div class="section-header">
          <h2>{{ 'DASHBOARD.YOUR_EVENTS' | translate }}</h2>
          <a routerLink="/events" class="view-all">{{ 'DASHBOARD.VIEW_ALL' | translate }} →</a>
        </div>

        <div *ngIf="loading" class="loading">
          {{ 'COMMON.LOADING' | translate }}...
        </div>

        <div *ngIf="!loading && events.length === 0" class="empty-state">
          <div class="empty-icon">📋</div>
          <h3>{{ 'DASHBOARD.NO_EVENTS' | translate }}</h3>
          <p>{{ 'DASHBOARD.NO_EVENTS_DESC' | translate }}</p>
          <a routerLink="/events/create" class="btn btn-primary">
            {{ 'DASHBOARD.CREATE_FIRST_EVENT' | translate }}
          </a>
        </div>

        <div *ngIf="!loading && events.length > 0" class="events-grid">
          <div *ngFor="let event of events" class="event-card" [routerLink]="['/events', event.id]">
            <div class="event-header">
              <span class="event-type-badge" [class]="event.eventType.toLowerCase()">
                {{ getEventTypeIcon(event.eventType) }} {{ event.eventType }}
              </span>
              <span class="event-status" [class]="event.status.toLowerCase()">
                {{ event.status }}
              </span>
            </div>
            <h3>{{ event.eventName }}</h3>
            <p class="event-date">📅 {{ event.eventDate | date:'mediumDate' }}</p>
            <div class="event-stats">
              <div class="event-stat">
                <span class="stat-value">₹{{ event.totalCollected | number }}</span>
                <span class="stat-label">{{ 'DASHBOARD.COLLECTED' | translate }}</span>
              </div>
              <div class="event-stat">
                <span class="stat-value">{{ event.guestCount }}</span>
                <span class="stat-label">{{ 'DASHBOARD.GUESTS' | translate }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Quick Actions -->
      <div class="quick-actions">
        <h2>{{ 'DASHBOARD.QUICK_ACTIONS' | translate }}</h2>
        <div class="actions-grid">
          <a routerLink="/events/create" class="action-card">
            <span class="action-icon">➕</span>
            <span>{{ 'DASHBOARD.ACTION_CREATE_EVENT' | translate }}</span>
          </a>
          <a routerLink="/payouts" class="action-card">
            <span class="action-icon">💳</span>
            <span>{{ 'DASHBOARD.ACTION_REQUEST_PAYOUT' | translate }}</span>
          </a>
          <a routerLink="/profile" class="action-card">
            <span class="action-icon">👤</span>
            <span>{{ 'DASHBOARD.ACTION_EDIT_PROFILE' | translate }}</span>
          </a>
          <a routerLink="/help" class="action-card">
            <span class="action-icon">❓</span>
            <span>{{ 'DASHBOARD.ACTION_GET_HELP' | translate }}</span>
          </a>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .dashboard-container {
      padding: 2rem;
      max-width: 1400px;
      margin: 0 auto;
    }

    .dashboard-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 2rem;
    }

    .welcome-section h1 {
      font-size: 1.75rem;
      color: #333;
      margin-bottom: 0.25rem;
    }

    .welcome-section p {
      color: #666;
    }

    .btn {
      display: inline-block;
      padding: 0.75rem 1.5rem;
      border-radius: 8px;
      text-decoration: none;
      font-weight: 600;
      transition: all 0.3s ease;
    }

    .btn-primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .btn-primary:hover {
      transform: translateY(-2px);
      box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
    }

    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 1.5rem;
      margin-bottom: 2rem;
    }

    .stat-card {
      background: white;
      padding: 1.5rem;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .stat-icon {
      font-size: 2.5rem;
    }

    .stat-info h3 {
      font-size: 1.5rem;
      color: #333;
      margin: 0;
    }

    .stat-info p {
      color: #666;
      margin: 0;
      font-size: 0.9rem;
    }

    .events-section {
      background: white;
      padding: 1.5rem;
      border-radius: 12px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.08);
      margin-bottom: 2rem;
    }

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 1.5rem;
    }

    .section-header h2 {
      color: #333;
      margin: 0;
    }

    .view-all {
      color: #667eea;
      text-decoration: none;
      font-weight: 500;
    }

    .view-all:hover {
      text-decoration: underline;
    }

    .loading {
      text-align: center;
      padding: 2rem;
      color: #666;
    }

    .empty-state {
      text-align: center;
      padding: 3rem;
    }

    .empty-icon {
      font-size: 4rem;
      margin-bottom: 1rem;
    }

    .empty-state h3 {
      color: #333;
      margin-bottom: 0.5rem;
    }

    .empty-state p {
      color: #666;
      margin-bottom: 1.5rem;
    }

    .events-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
      gap: 1.5rem;
    }

    .event-card {
      border: 1px solid #eee;
      border-radius: 12px;
      padding: 1.5rem;
      cursor: pointer;
      transition: all 0.3s ease;
    }

    .event-card:hover {
      border-color: #667eea;
      box-shadow: 0 5px 20px rgba(102, 126, 234, 0.1);
    }

    .event-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 1rem;
    }

    .event-type-badge {
      padding: 0.25rem 0.75rem;
      border-radius: 20px;
      font-size: 0.8rem;
      font-weight: 500;
    }

    .event-type-badge.wedding {
      background: #fff0f0;
      color: #e53935;
    }

    .event-type-badge.birthday {
      background: #fff8e1;
      color: #ff8f00;
    }

    .event-type-badge.anniversary {
      background: #e8f5e9;
      color: #43a047;
    }

    .event-type-badge.baby_shower {
      background: #e3f2fd;
      color: #1e88e5;
    }

    .event-status {
      padding: 0.25rem 0.5rem;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 600;
      text-transform: uppercase;
    }

    .event-status.active {
      background: #e8f5e9;
      color: #2e7d32;
    }

    .event-status.draft {
      background: #f5f5f5;
      color: #757575;
    }

    .event-status.completed {
      background: #e3f2fd;
      color: #1565c0;
    }

    .event-card h3 {
      color: #333;
      margin: 0 0 0.5rem 0;
      font-size: 1.1rem;
    }

    .event-date {
      color: #666;
      font-size: 0.9rem;
      margin-bottom: 1rem;
    }

    .event-stats {
      display: flex;
      gap: 2rem;
      padding-top: 1rem;
      border-top: 1px solid #eee;
    }

    .event-stat {
      display: flex;
      flex-direction: column;
    }

    .stat-value {
      font-size: 1.1rem;
      font-weight: 600;
      color: #333;
    }

    .stat-label {
      font-size: 0.8rem;
      color: #888;
    }

    .quick-actions h2 {
      color: #333;
      margin-bottom: 1rem;
    }

    .actions-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 1rem;
    }

    .action-card {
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

    .action-card:hover {
      transform: translateY(-3px);
      box-shadow: 0 5px 20px rgba(0,0,0,0.12);
    }

    .action-icon {
      font-size: 2rem;
    }

    @media (max-width: 768px) {
      .dashboard-header {
        flex-direction: column;
        gap: 1rem;
        text-align: center;
      }

      .dashboard-container {
        padding: 1rem;
      }
    }
  `]
})
export class DashboardComponent implements OnInit {
  userName = '';
  loading = true;
  events: Event[] = [];
  stats: DashboardStats = {
    totalEvents: 0,
    totalCollected: 0,
    totalGuests: 0,
    pendingPayouts: 0
  };

  constructor(
    private apiService: ApiService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    this.userName = user?.firstName || 'User';
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    this.loading = true;
    
    // Load events using the typed method
    this.apiService.getMyEvents().subscribe({
      next: (response) => {
        console.log('Events response:', response);
        // ApiResponse wraps PagedResponse which has content array
        const events = response?.data?.content || [];
        this.events = events.slice(0, 4); // Show only first 4
        this.calculateStats(events);
        this.loading = false;
      },
      error: (err) => {
        console.error('Failed to load events:', err);
        this.events = [];
        this.loading = false;
      }
    });
  }

  calculateStats(events: Event[]): void {
    this.stats.totalEvents = events.length;
    this.stats.totalCollected = events.reduce((sum, e) => sum + (e.totalCollected || 0), 0);
    this.stats.totalGuests = events.reduce((sum, e) => sum + (e.guestCount || 0), 0);
    // Pending payouts would come from a separate API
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
}
