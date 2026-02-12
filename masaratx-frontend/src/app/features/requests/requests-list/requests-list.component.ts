import { Component, OnInit } from '@angular/core';
import { WorkflowService } from '@core/services/workflow.service';
import { WorkflowRequest } from '@core/models/workflow.model';

@Component({
  selector: 'app-requests-list',
  templateUrl: './requests-list.component.html',
  styleUrls: ['./requests-list.component.scss']
})
export class RequestsListComponent implements OnInit {
  requests: WorkflowRequest[] = [];
  isLoading = false;

  constructor(private workflowService: WorkflowService) {}

  ngOnInit(): void {
    this.loadRequests();
  }

  loadRequests(): void {
    this.isLoading = true;
    this.workflowService.getRequests().subscribe({
      next: (requests) => {
        this.requests = requests;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading requests:', error);
        this.isLoading = false;
      }
    });
  }

  approveRequest(requestId: string): void {
    this.workflowService.approveRequest(requestId).subscribe({
      next: () => {
        this.loadRequests();
      },
      error: (error) => {
        console.error('Error approving request:', error);
      }
    });
  }

  rejectRequest(requestId: string): void {
    this.workflowService.rejectRequest(requestId).subscribe({
      next: () => {
        this.loadRequests();
      },
      error: (error) => {
        console.error('Error rejecting request:', error);
      }
    });
  }
}

