import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule, Routes } from '@angular/router';
import { SharedModule } from '@shared/shared.module';
import { WorkflowsListComponent } from './workflows-list/workflows-list.component';
import { WorkflowDetailComponent } from './workflow-detail/workflow-detail.component';

const routes: Routes = [
  {
    path: '',
    component: WorkflowsListComponent
  },
  {
    path: ':id',
    component: WorkflowDetailComponent
  }
];

@NgModule({
  declarations: [
    WorkflowsListComponent,
    WorkflowDetailComponent
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule.forChild(routes),
    SharedModule
  ]
})
export class WorkflowsModule { }

