import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-language-switcher',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="language-switcher">
      <button 
        class="lang-btn" 
        [class.active]="currentLang === 'en'"
        (click)="switchLanguage('en')">
        EN
      </button>
      <span class="divider">|</span>
      <button 
        class="lang-btn hindi" 
        [class.active]="currentLang === 'hi'"
        (click)="switchLanguage('hi')">
        हिंदी
      </button>
    </div>
  `,
  styles: [`
    .language-switcher {
      display: flex;
      align-items: center;
      gap: 4px;
    }
    
    .lang-btn {
      background: none;
      border: none;
      padding: 6px 10px;
      cursor: pointer;
      font-size: 0.875rem;
      font-weight: 500;
      color: var(--text-secondary);
      border-radius: var(--radius-sm);
      transition: all 0.2s ease;
      
      &:hover {
        background: var(--bg-tertiary);
        color: var(--text-primary);
      }
      
      &.active {
        background: var(--primary);
        color: white;
      }
      
      &.hindi {
        font-family: 'Noto Sans Devanagari', sans-serif;
      }
    }
    
    .divider {
      color: var(--border-color);
    }
  `]
})
export class LanguageSwitcherComponent {
  currentLang: string;
  
  constructor(private translate: TranslateService) {
    this.currentLang = this.translate.currentLang || 'en';
    
    this.translate.onLangChange.subscribe(event => {
      this.currentLang = event.lang;
    });
  }
  
  switchLanguage(lang: string): void {
    this.translate.use(lang);
  }
}
