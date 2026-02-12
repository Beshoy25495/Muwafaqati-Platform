import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { WorkflowService } from '@core/services/workflow.service';
import { Workflow } from '@core/models/workflow.model';

@Component({
  selector: 'app-workflows-list',
  templateUrl: './workflows-list.component.html',
  styleUrls: ['./workflows-list.component.scss']
})
export class WorkflowsListComponent implements OnInit {
  workflows: Workflow[] = [];
  isLoading = false;

  constructor(
    private workflowService: WorkflowService,
    private router: Router
  ) {}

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

  viewWorkflow(id: string): void {
    this.router.navigate(['/workflows', id]);
  }
}

