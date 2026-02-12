export interface Workflow {
  id: string;
  name: string;
  description?: string;
  companyId: string;
  status: WorkflowStatus;
  steps: WorkflowStep[];
  createdAt?: string;
  updatedAt?: string;
}

export interface WorkflowStep {
  id: string;
  name: string;
  order: number;
  approverRole?: string;
  approverUserId?: string;
  isRequired: boolean;
}

export enum WorkflowStatus {
  DRAFT = 'DRAFT',
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE'
}

export interface WorkflowRequest {
  id: string;
  workflowId: string;
  requesterId: string;
  status: RequestStatus;
  currentStep?: number;
  data?: Record<string, any>;
  createdAt?: string;
  updatedAt?: string;
}

export enum RequestStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  CANCELLED = 'CANCELLED'
}
