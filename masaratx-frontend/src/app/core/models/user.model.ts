export interface User {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  role: string; // Can be any role string from backend
  branchId?: number; // Branch ID from backend
  portalId?: number;
  organizationId?: number;
  organizationName?: string;
  enabled?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface LoginRequest {
  usernameOrEmail: string;
  password: string;
  // organizationId and portalId are now extracted from JWT token claims, not from UI
}

export interface LoginResponse {
  token?: string; // Legacy support
  accessToken?: string;
  refreshToken: string;
  tokenType?: string;
  user?: User;
  expiresIn: number;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  companyName?: string;
}
