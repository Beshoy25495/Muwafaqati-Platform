export interface SubscriptionRequest {
  companyName: string;
  companyEmail: string;
  contactPerson: string;
  phoneNumber: string;
  address?: string;
  numberOfUsers: number;
  planType: SubscriptionPlan;
  message?: string;
}

export enum SubscriptionPlan {
  BASIC = 'BASIC',
  PROFESSIONAL = 'PROFESSIONAL',
  ENTERPRISE = 'ENTERPRISE'
}

export interface Subscription {
  id: string;
  companyName: string;
  companyEmail: string;
  contactPerson: string;
  phoneNumber: string;
  address?: string;
  numberOfUsers: number;
  planType: SubscriptionPlan;
  status: SubscriptionStatus;
  createdAt?: string;
  updatedAt?: string;
}

export enum SubscriptionStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  ACTIVE = 'ACTIVE',
  EXPIRED = 'EXPIRED'
}

