import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../services/auth.service';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(private authService: AuthService) {}

  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const token = this.authService.getToken();
    const user = this.authService.getCurrentUser();
    
    let headers: { [key: string]: string } = {};
    
    // Add authorization token
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }
    
    // Add tenant headers from user context
    if (user) {
      if (user.portalId) {
        headers['X-Portal-Id'] = user.portalId.toString();
      }
      if (user.organizationId) {
        headers['X-Organization-Id'] = user.organizationId.toString();
      }
      if (user.id) {
        headers['X-User-Id'] = user.id.toString();
      }
    }
    
    if (Object.keys(headers).length > 0) {
      request = request.clone({
        setHeaders: headers
      });
    }

    return next.handle(request);
  }
}

