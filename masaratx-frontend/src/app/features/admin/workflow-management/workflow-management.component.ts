import { Component, OnInit } from '@angular/core';
import { WorkflowService } from '@core/services/workflow.service';
import { Workflow } from '@core/models/workflow.model';

@Component({
  selector: 'app-workflow-management',
  templateUrl: './workflow-management.component.html',
  styleUrls: ['./workflow-management.component.scss']
})
export class WorkflowManagementComponent implements OnInit {
  workflows: Workflow[] = [];
  isLoading = false;

  constructor(private workflowService: WorkflowService) {}

  ngOnInit(): void {
    this.loadWorkflows();
  }

  loadWorkflows(): void {
    this.isLoading = true;
    this.workflowService.getWorkflows().subscribe({
      next: (workflows) => {
        this.workflows = workflows;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading workflows:', error);
        this.isLoading = false;
      }
    });
  }
}

