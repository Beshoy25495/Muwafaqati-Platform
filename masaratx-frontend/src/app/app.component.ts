import { Component } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';
import { AuthService } from './core/services/auth.service';
import { routeAnimations } from './core/animations/animations';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
  animations: [routeAnimations]
})
export class AppComponent {
  title = 'masaratx Platform';
  routeAnimationState = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {
    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe((event: any) => {
        this.routeAnimationState = event.url;
      });
  }

  isAuthenticated(): boolean {
    return this.authService.isAuthenticated();
  }

  getRouteAnimationData(): string {
    return this.routeAnimationState;
  }
}

