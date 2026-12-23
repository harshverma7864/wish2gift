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
  `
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
