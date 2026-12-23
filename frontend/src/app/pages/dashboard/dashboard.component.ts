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
      </div>

      <!-- Events Section -->
      <div class="events-section">
        <div class="section-header">
          <h2>{{ 'DASHBOARD.YOUR_EVENTS' | translate }}</h2>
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
  `
})
export class DashboardComponent implements OnInit {
  userName = '';
  loading = true;
  events: Event[] = [];
  stats: DashboardStats = {
    totalEvents: 0,
    totalCollected: 0,
    totalGuests: 0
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
        // ApiResponse wraps PagedResponse which has content array
        const events = response?.data?.content || [];
        this.events = events;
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
