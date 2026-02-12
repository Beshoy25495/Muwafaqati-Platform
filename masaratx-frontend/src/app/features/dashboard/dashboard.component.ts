import { Component, OnInit } from '@angular/core';
import { WorkflowService } from '@core/services/workflow.service';
import { Workflow, WorkflowRequest } from '@core/models/workflow.model';
import { fadeIn, staggerList, bounceIn, slideUp } from '@core/animations/animations';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
  animations: [fadeIn, staggerList, bounceIn, slideUp]
})
export class DashboardComponent implements OnInit {
  workflows: Workflow[] = [];
  requests: WorkflowRequest[] = [];
  isLoading = false;
  stats = {
    totalWorkflows: 0,
    activeWorkflows: 0,
    pendingRequests: 0,
    approvedRequests: 0
  };

  constructor(private workflowService: WorkflowService) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.isLoading = true;
    
    this.workflowService.getWorkflows().subscribe({
      next: (workflows) => {
        this.workflows = workflows;
        this.stats.totalWorkflows = workflows.length;
        this.stats.activeWorkflows = workflows.filter(w => w.status === 'ACTIVE').length;
      },
      error: (error) => {
        console.error('Error loading workflows:', error);
        this.isLoading = false;
      }
    });

    this.workflowService.getRequests().subscribe({
      next: (requests) => {
        this.requests = requests;
        this.stats.pendingRequests = requests.filter(r => r.status === 'PENDING').length;
        this.stats.approvedRequests = requests.filter(r => r.status === 'APPROVED').length;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading requests:', error);
        this.isLoading = false;
      }
    });
  }
}

