import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { WorkflowService } from '@core/services/workflow.service';
import { Workflow } from '@core/models/workflow.model';

@Component({
  selector: 'app-workflow-detail',
  templateUrl: './workflow-detail.component.html',
  styleUrls: ['./workflow-detail.component.scss']
})
export class WorkflowDetailComponent implements OnInit {
  workflow: Workflow | null = null;
  isLoading = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private workflowService: WorkflowService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadWorkflow(id);
    }
  }

  loadWorkflow(id: string): void {
    this.isLoading = true;
    this.workflowService.getWorkflowById(id).subscribe({
      next: (workflow) => {
        this.workflow = workflow;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading workflow:', error);
        this.isLoading = false;
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/workflows']);
  }
}

