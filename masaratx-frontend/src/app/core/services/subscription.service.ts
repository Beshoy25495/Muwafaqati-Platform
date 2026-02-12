import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';
import { SubscriptionRequest, Subscription } from '../models/subscription.model';

@Injectable({
  providedIn: 'root'
})
export class SubscriptionService {
  constructor(private http: HttpClient) {}

  createSubscriptionRequest(request: SubscriptionRequest): Observable<Subscription> {
    return this.http.post<Subscription>(`${environment.apiGatewayUrl}/api/subscriptions`, request);
  }

  getSubscriptions(): Observable<Subscription[]> {
    return this.http.get<Subscription[]>(`${environment.apiGatewayUrl}/api/subscriptions`);
  }

  approveSubscription(id: string): Observable<Subscription> {
    return this.http.post<Subscription>(`${environment.apiGatewayUrl}/api/subscriptions/${id}/approve`, {});
  }

  rejectSubscription(id: string): Observable<Subscription> {
    return this.http.post<Subscription>(`${environment.apiGatewayUrl}/api/subscriptions/${id}/reject`, {});
  }
}

