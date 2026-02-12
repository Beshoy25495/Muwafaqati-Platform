import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule, Routes } from '@angular/router';
import { SharedModule } from '@shared/shared.module';
import { AdminDashboardComponent } from './admin-dashboard/admin-dashboard.component';
import { UserManagementComponent } from './user-management/user-management.component';
import { WorkflowManagementComponent } from './workflow-management/workflow-management.component';
import { AdminSettingsComponent } from './admin-settings/admin-settings.component';
import { AuditLogsComponent } from './audit-logs/audit-logs.component';
import { RoleGuard } from '@core/guards/role.guard';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';

const routes: Routes = [
  {
    path: '',
    component: AdminDashboardComponent,
    data: { roles: ['ADMIN'] }
  },
  {
    path: 'users',
    component: UserManagementComponent,
    data: { roles: ['ADMIN'] }
  },
  {
    path: 'workflows',
    component: WorkflowManagementComponent,
    data: { roles: ['ADMIN'] }
  },
  {
    path: 'settings',
    component: AdminSettingsComponent,
    data: { roles: ['ADMIN'] }
  },
  {
    path: 'audit',
    component: AuditLogsComponent,
    data: { roles: ['ADMIN'] }
  }
];

@NgModule({
  declarations: [
    AdminDashboardComponent,
    UserManagementComponent,
    WorkflowManagementComponent,
    AdminSettingsComponent,
    AuditLogsComponent
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule.forChild(routes),
    SharedModule
  ]
})
export class AdminModule { }

