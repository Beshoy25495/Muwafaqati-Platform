import { Injectable } from '@angular/core';
import { Router, Routes } from '@angular/router';
import { User } from '../models/user.model';

export interface RouteConfig {
  path: string;
  label: string;
  icon?: string;
  roles?: string[];
  children?: RouteConfig[];
}

@Injectable({
  providedIn: 'root'
})
export class RoutingService {
  private dynamicRoutes: Routes = [];

  constructor(private router: Router) {}

  getRoutesForUser(user: User | null): RouteConfig[] {
    if (!user) {
      return [];
    }

    const allRoutes: RouteConfig[] = [
      {
        path: '/dashboard',
        label: 'DASHBOARD',
        icon: 'dashboard',
        roles: ['USER', 'ADMIN', 'MANAGER']
      },
      {
        path: '/workflows',
        label: 'WORKFLOWS',
        icon: 'workflow',
        roles: ['USER', 'ADMIN', 'MANAGER']
      },
      {
        path: '/requests',
        label: 'REQUESTS',
        icon: 'requests',
        roles: ['USER', 'ADMIN', 'MANAGER']
      },
      {
        path: '/admin',
        label: 'ADMIN_PANEL',
        icon: 'admin',
        roles: ['ADMIN'],
        children: [
          {
            path: '/admin/users',
            label: 'USER_MANAGEMENT',
            icon: 'users',
            roles: ['ADMIN']
          },
          {
            path: '/admin/workflows',
            label: 'WORKFLOW_MANAGEMENT',
            icon: 'workflow',
            roles: ['ADMIN']
          },
          {
            path: '/admin/settings',
            label: 'SETTINGS',
            icon: 'settings',
            roles: ['ADMIN']
          },
          {
            path: '/admin/audit',
            label: 'AUDIT_LOGS',
            icon: 'audit',
            roles: ['ADMIN']
          }
        ]
      },
      {
        path: '/users',
        label: 'USERS',
        icon: 'users',
        roles: ['ADMIN', 'MANAGER']
      }
    ];

    return allRoutes.filter(route => this.hasAccess(route, user));
  }

  private hasAccess(route: RouteConfig, user: User): boolean {
    if (!route.roles || route.roles.length === 0) {
      return true;
    }
    return route.roles.includes(user.role);
  }

  hasRouteAccess(path: string, user: User | null): boolean {
    if (!user) return false;
    const routes = this.getRoutesForUser(user);
    return routes.some(r => r.path === path || r.children?.some(c => c.path === path));
  }
}

