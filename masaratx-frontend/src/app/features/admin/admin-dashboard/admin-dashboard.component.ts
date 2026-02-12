import { Component, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { AuthService } from '@core/services/auth.service';
import { UserService } from '@core/services/user.service';
import { WorkflowService } from '@core/services/workflow.service';
import { User } from '@core/models/user.model';
import { fadeIn, staggerList, bounceIn, slideUp } from '@core/animations/animations';

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.scss'],
  animations: [fadeIn, staggerList, bounceIn, slideUp]
})
export class AdminDashboardComponent implements OnInit {
  stats = {
    totalUsers: 0,
    activeUsers: 0,
    totalWorkflows: 0,
    pendingApprovals: 0
  };
  isLoading = false;

  constructor(
    private translate: TranslateService,
    private authService: AuthService,
    private userService: UserService,
    private workflowService: WorkflowService
  ) {}

  ngOnInit(): void {
    this.loadStatistics();
  }

  loadStatistics(): void {
    this.isLoading = true;

    this.userService.getUsers().subscribe({
      next: (users) => {
        this.stats.totalUsers = users.length;
        this.stats.activeUsers = users.filter(u => u.enabled).length;
      },
      error: (error) => {
        console.error('Error loading users:', error);
      }
    });

    this.workflowService.getWorkflows().subscribe({
      next: (workflows) => {
        this.stats.totalWorkflows = workflows.length;
      },
      error: (error) => {
        console.error('Error loading workflows:', error);
      }
    });

    this.workflowService.getRequests().subscribe({
      next: (requests) => {
        this.stats.pendingApprovals = requests.filter(r => r.status === 'PENDING').length;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading requests:', error);
        this.isLoading = false;
      }
    });
  }
}

