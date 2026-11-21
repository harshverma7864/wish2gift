import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterLink } from '@angular/router';
import { TranslateService, TranslateModule } from '@ngx-translate/core';
import { LanguageSwitcherComponent } from './shared/components/language-switcher/language-switcher.component';
import { NavbarComponent } from './shared/components/navbar/navbar.component';
import { FooterComponent } from './shared/components/footer/footer.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,
    TranslateModule,
    LanguageSwitcherComponent,
    NavbarComponent,
    FooterComponent
  ],
  template: `
    <div class="app-container">
      <app-navbar></app-navbar>
      
      <main class="main-content">
        <router-outlet></router-outlet>
      </main>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .app-container {
      min-height: 100vh;
      display: flex;
      flex-direction: column;
    }
    
    .main-content {
      flex: 1;
      padding-top: 70px; /* Navbar height */
    }
  `]
})
export class AppComponent implements OnInit {
  
  constructor(private translate: TranslateService) {
    // Set available languages
    translate.addLangs(['en', 'hi']);
    
    // Get saved language or use browser language
    const savedLang = localStorage.getItem('giftwish_lang');
    const browserLang = translate.getBrowserLang();
    const defaultLang = savedLang || (browserLang?.match(/en|hi/) ? browserLang : 'en');
    
    translate.setDefaultLang('en');
    translate.use(defaultLang);
  }
  
  ngOnInit(): void {
    // Update HTML lang attribute when language changes
    this.translate.onLangChange.subscribe(event => {
      document.documentElement.lang = event.lang;
      localStorage.setItem('giftwish_lang', event.lang);
    });
  }
}
