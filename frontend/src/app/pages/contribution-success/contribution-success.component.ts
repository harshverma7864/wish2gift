import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-contribution-success',
  standalone: true,
  imports: [CommonModule, RouterModule, TranslateModule],
  template: `
    <div class="success-container">
      <div class="success-card">
        <div class="success-icon">🎉</div>
        <h1>{{ 'SUCCESS.TITLE' | translate }}</h1>
        <p class="amount">₹{{ amount | number }}</p>
        <p class="message">{{ 'SUCCESS.MESSAGE' | translate }}</p>
        
        <div class="actions">
          <a [routerLink]="['/events', eventId]" class="btn btn-primary">
            {{ 'SUCCESS.VIEW_EVENT' | translate }}
          </a>
          <a routerLink="/" class="btn btn-outline">
            {{ 'SUCCESS.GO_HOME' | translate }}
          </a>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .success-container {
      min-height: calc(100vh - 140px);
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 2rem;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
    .success-card {
      background: white;
      padding: 3rem;
      border-radius: 20px;
      text-align: center;
      max-width: 450px;
      box-shadow: 0 20px 60px rgba(0,0,0,0.3);
    }
    .success-icon { font-size: 5rem; margin-bottom: 1rem; }
    h1 { color: #333; margin-bottom: 0.5rem; }
    .amount { font-size: 2.5rem; font-weight: 700; color: #667eea; margin-bottom: 0.5rem; }
    .message { color: #666; margin-bottom: 2rem; }
    .actions { display: flex; flex-direction: column; gap: 1rem; }
    .btn {
      padding: 1rem 2rem;
      border-radius: 8px;
      text-decoration: none;
      font-weight: 600;
      text-align: center;
    }
    .btn-primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }
    .btn-outline {
      background: white;
      border: 2px solid #667eea;
      color: #667eea;
    }
  `]
})
export class ContributionSuccessComponent implements OnInit {
  eventId = '';
  amount = 0;

  constructor(private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.eventId = this.route.snapshot.queryParamMap.get('eventId') || '';
    this.amount = Number(this.route.snapshot.queryParamMap.get('amount')) || 0;
  }
}
