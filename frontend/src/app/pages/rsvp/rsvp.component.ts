import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-rsvp',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, TranslateModule],
  template: `
    <div class="rsvp-container">
      <div class="error-message" *ngIf="!event && error">{{ error }}</div>
      <div class="rsvp-card" *ngIf="event">
        <div class="rsvp-header">
          <h1>{{ 'RSVP.TITLE' | translate }}</h1>
          <h2>{{ event.eventName }}</h2>
          <p>📅 {{ event.eventDate | date:'fullDate' }}</p>
          <p *ngIf="event.venue">📍 {{ event.venue }}</p>
        </div>

        <form (ngSubmit)="submitRsvp()" #rsvpForm="ngForm" *ngIf="!submitted">
          <div class="form-group">
            <label>{{ 'RSVP.NAME' | translate }} *</label>
            <input type="text" [(ngModel)]="rsvp.guestName" name="guestName" maxlength="100"
                   required class="form-control" />
          </div>

          <div class="form-group">
            <label>{{ 'RSVP.EMAIL' | translate }} *</label>
            <input type="email" [(ngModel)]="rsvp.email" name="email" 
                   required email class="form-control" />
          </div>

          <div class="form-group">
            <label>{{ 'RSVP.PHONE' | translate }}</label>
            <input type="tel" [(ngModel)]="rsvp.phone" name="phone" maxlength="15" class="form-control" />
          </div>

          <div class="form-group">
            <label>{{ 'RSVP.STATUS' | translate }} *</label>
            <div class="rsvp-options">
              <label class="rsvp-option" [class.selected]="rsvp.status === 'ATTENDING'">
                <input type="radio" [(ngModel)]="rsvp.status" name="status" value="ATTENDING" />
                <span class="icon">✅</span>
                <span>{{ 'RSVP.ATTENDING' | translate }}</span>
              </label>
              <label class="rsvp-option" [class.selected]="rsvp.status === 'NOT_ATTENDING'">
                <input type="radio" [(ngModel)]="rsvp.status" name="status" value="NOT_ATTENDING" />
                <span class="icon">❌</span>
                <span>{{ 'RSVP.NOT_ATTENDING' | translate }}</span>
              </label>
              <label class="rsvp-option" [class.selected]="rsvp.status === 'MAYBE'">
                <input type="radio" [(ngModel)]="rsvp.status" name="status" value="MAYBE" />
                <span class="icon">🤔</span>
                <span>{{ 'RSVP.MAYBE' | translate }}</span>
              </label>
            </div>
          </div>

          <div class="form-group" *ngIf="rsvp.status === 'ATTENDING'">
            <label>{{ 'RSVP.GUESTS_COUNT' | translate }}</label>
            <input type="number" [(ngModel)]="rsvp.numberOfGuests" name="numberOfGuests" 
                   min="1" max="10" class="form-control" />
          </div>

          <div class="form-group">
            <label>{{ 'RSVP.MESSAGE' | translate }}</label>
            <textarea [(ngModel)]="rsvp.message" name="message" rows="3" maxlength="500" 
                      class="form-control"></textarea>
          </div>

          <div *ngIf="error" class="error-message">{{ error }}</div>

          <button type="submit" class="btn btn-primary btn-block" 
                  [disabled]="!rsvpForm.valid || loading">
            {{ loading ? ('COMMON.LOADING' | translate) : ('RSVP.SUBMIT' | translate) }}
          </button>
        </form>

        <div class="success-message" *ngIf="submitted">
          <div class="success-icon">✅</div>
          <h3>{{ 'RSVP.SUCCESS_TITLE' | translate }}</h3>
          <p>{{ 'RSVP.SUCCESS_MESSAGE' | translate }}</p>
          <a [routerLink]="['/events', eventId]" class="btn btn-outline">
            {{ 'RSVP.VIEW_EVENT' | translate }}
          </a>
        </div>
      </div>
    </div>
  `
})
export class RsvpComponent implements OnInit {
  eventId = '';
  event: any = null;
  loading = false;
  submitted = false;
  error = '';

  rsvp = {
    guestName: '',
    email: '',
    phone: '',
    status: '',
    numberOfGuests: 1,
    message: ''
  };

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private apiService: ApiService
  ) {}

  ngOnInit(): void {
    this.eventId = this.route.snapshot.paramMap.get('eventId') || '';
    if (this.eventId) {
      this.loadEvent();
    }
  }

  loadEvent(): void {
    this.apiService.get<any>(`/events/${this.eventId}`).subscribe({
      next: (response) => this.event = response.data,
      error: () => this.error = 'Event not found'
    });
  }

  submitRsvp(): void {
    this.loading = true;
    this.error = '';

    this.apiService.post(`/events/${this.eventId}/rsvp`, this.rsvp).subscribe({
      next: () => {
        this.submitted = true;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to submit RSVP';
        this.loading = false;
      }
    });
  }
}
