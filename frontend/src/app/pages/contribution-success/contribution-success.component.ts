import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';

import { CoupleComponent } from '../../shared/components/couple/couple.component';

@Component({
  selector: 'app-contribution-success',
  standalone: true,
  imports: [CoupleComponent, CommonModule, RouterModule, TranslateModule],
  template: `
    <div class="success-container">
      <div class="success-card">
        <app-couple></app-couple>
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
  `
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
