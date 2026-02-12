import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '@core/services/auth.service';
import { RoutingService, RouteConfig } from '@core/services/routing.service';
import { TranslationService } from '@core/services/translation.service';
import { User } from '@core/models/user.model';
import { slideIn, fadeIn, rotateIn } from '@core/animations/animations';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.scss'],
  animations: [slideIn, fadeIn, rotateIn]
})
export class HeaderComponent implements OnInit {
  currentUser: User | null = null;
  isMenuOpen = false;
  availableRoutes: RouteConfig[] = [];
  currentLang: string = 'en';

  constructor(
    private authService: AuthService,
    private router: Router,
    private routingService: RoutingService,
    private translationService: TranslationService
  ) {}

  ngOnInit(): void {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
      if (user) {
        this.availableRoutes = this.routingService.getRoutesForUser(user);
      }
    });

    this.translationService.currentLang$.subscribe(lang => {
      this.currentLang = lang;
    });
  }

  toggleMenu(): void {
    this.isMenuOpen = !this.isMenuOpen;
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/auth/login']);
  }

  getUserDisplayName(): string {
    if (!this.currentUser) return '';
    return `${this.currentUser.firstName} ${this.currentUser.lastName}`.trim() || this.currentUser.username;
  }

  toggleLanguage(): void {
    const newLang = this.currentLang === 'en' ? 'ar' : 'en';
    this.translationService.setLanguage(newLang);
  }
}
