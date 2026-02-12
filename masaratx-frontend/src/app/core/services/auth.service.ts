import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { map, tap } from 'rxjs/operators';
import { environment } from '@environments/environment';
import {
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  User,
} from '../models/user.model';

interface BaseResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly TOKEN_KEY = 'auth_token';
  private readonly REFRESH_TOKEN_KEY = 'refresh_token';
  private readonly USER_KEY = 'user_data';

  private currentUserSubject = new BehaviorSubject<User | null>(
    this.getUserFromStorage()
  );
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {}

  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<BaseResponse<LoginResponse>>(
        `${environment.apiGatewayUrl}/api/auth/login`,
        credentials
      )
      .pipe(
        map((response) => {
          const data = response.data || (response as any);
          // User data is already in the correct format from backend
          return data;
        }),
        tap((loginResponse) => {
          const token = loginResponse.accessToken || loginResponse.token;
          if (token) {
            this.setToken(token);
          }
          if (loginResponse.refreshToken) {
            this.setRefreshToken(loginResponse.refreshToken);
          }
          if (loginResponse.user) {
            this.setUser(loginResponse.user);
            this.currentUserSubject.next(loginResponse.user);
          }
        })
      );
  }

  register(data: RegisterRequest): Observable<any> {
    return this.http.post(
      `${environment.apiGatewayUrl}/api/auth/register`,
      data
    );
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.REFRESH_TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
    this.currentUserSubject.next(null);
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  getRefreshToken(): string | null {
    return localStorage.getItem(this.REFRESH_TOKEN_KEY);
  }

  setToken(token: string): void {
    localStorage.setItem(this.TOKEN_KEY, token);
  }

  setRefreshToken(refreshToken: string): void {
    localStorage.setItem(this.REFRESH_TOKEN_KEY, refreshToken);
  }

  setUser(user: User): void {
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
  }

  getUserFromStorage(): User | null {
    const userData = localStorage.getItem(this.USER_KEY);
    return userData ? JSON.parse(userData) : null;
  }

  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  refreshToken(): Observable<LoginResponse> {
    const refreshToken = this.getRefreshToken();
    if (!refreshToken) {
      throw new Error('No refresh token available');
    }
    return this.http
      .post<BaseResponse<LoginResponse>>(
        `${environment.apiGatewayUrl}/api/auth/refresh`,
        { refreshToken }
      )
      .pipe(
        map((response) => response.data || (response as any)),
        tap((loginResponse) => {
          const token = loginResponse.accessToken || loginResponse.token;
          if (token) {
            this.setToken(token);
          }
          if (loginResponse.refreshToken) {
            this.setRefreshToken(loginResponse.refreshToken);
          }
        })
      );
  }
}
