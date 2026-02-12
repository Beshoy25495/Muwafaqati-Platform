import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';
import { Workflow, WorkflowRequest } from '../models/workflow.model';

@Injectable({
  providedIn: 'root'
})
export class WorkflowService {
  constructor(private http: HttpClient) {}

  getWorkflows(): Observable<Workflow[]> {
    return this.http.get<Workflow[]>(`${environment.apiGatewayUrl}/api/workflows`);
  }

  getWorkflowById(id: string): Observable<Workflow> {
    return this.http.get<Workflow>(`${environment.apiGatewayUrl}/api/workflows/${id}`);
  }

  createWorkflow(workflow: Partial<Workflow>): Observable<Workflow> {
    return this.http.post<Workflow>(`${environment.apiGatewayUrl}/api/workflows`, workflow);
  }

  updateWorkflow(id: string, workflow: Partial<Workflow>): Observable<Workflow> {
    return this.http.put<Workflow>(`${environment.apiGatewayUrl}/api/workflows/${id}`, workflow);
  }

  deleteWorkflow(id: string): Observable<void> {
    return this.http.delete<void>(`${environment.apiGatewayUrl}/api/workflows/${id}`);
  }

  getRequests(): Observable<WorkflowRequest[]> {
    return this.http.get<WorkflowRequest[]>(`${environment.apiGatewayUrl}/api/workflows/requests`);
  }

  createRequest(request: Partial<WorkflowRequest>): Observable<WorkflowRequest> {
    return this.http.post<WorkflowRequest>(`${environment.apiGatewayUrl}/api/workflows/requests`, request);
  }

  approveRequest(requestId: string, comment?: string): Observable<WorkflowRequest> {
    return this.http.post<WorkflowRequest>(`${environment.apiGatewayUrl}/api/workflows/requests/${requestId}/approve`, { comment });
  }

  rejectRequest(requestId: string, comment?: string): Observable<WorkflowRequest> {
    return this.http.post<WorkflowRequest>(`${environment.apiGatewayUrl}/api/workflows/requests/${requestId}/reject`, { comment });
  }
}

