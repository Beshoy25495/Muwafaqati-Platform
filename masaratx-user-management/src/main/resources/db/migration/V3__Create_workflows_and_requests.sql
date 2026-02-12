-- Flyway Migration: Create workflows, workflow steps, requests, and approvals tables
-- Version: 3

-- Workflows table (Legacy - kept for backward compatibility)
-- Note: This uses organization_id instead of company_id to match current schema
CREATE TABLE IF NOT EXISTS workflows (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    workflow_type VARCHAR(100),
    definition JSONB NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_workflow_organization FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE
);

-- Workflow Steps table
CREATE TABLE IF NOT EXISTS workflow_steps (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL,
    step_order INTEGER NOT NULL,
    step_name VARCHAR(255) NOT NULL,
    approver_role VARCHAR(50),
    approver_user_id BIGINT,
    sla_hours INTEGER,
    is_parallel BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_step_workflow FOREIGN KEY (workflow_id) REFERENCES workflows(id) ON DELETE CASCADE,
    CONSTRAINT fk_step_approver FOREIGN KEY (approver_user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Requests table (Legacy - kept for backward compatibility)
-- Note: This uses organization_id instead of company_id to match current schema
CREATE TABLE IF NOT EXISTS requests (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    workflow_id BIGINT NOT NULL,
    requester_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    request_data JSONB,
    status VARCHAR(50) DEFAULT 'PENDING',
    current_step_id BIGINT,
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_request_organization FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,
    CONSTRAINT fk_request_workflow FOREIGN KEY (workflow_id) REFERENCES workflows(id) ON DELETE CASCADE,
    CONSTRAINT fk_request_requester FOREIGN KEY (requester_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_request_step FOREIGN KEY (current_step_id) REFERENCES workflow_steps(id) ON DELETE SET NULL
);

-- Approvals table
CREATE TABLE IF NOT EXISTS approvals (
    id BIGSERIAL PRIMARY KEY,
    request_id BIGINT NOT NULL,
    step_id BIGINT NOT NULL,
    approver_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    comments TEXT,
    approved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    sla_deadline TIMESTAMP,
    is_on_time BOOLEAN,
    CONSTRAINT fk_approval_request FOREIGN KEY (request_id) REFERENCES requests(id) ON DELETE CASCADE,
    CONSTRAINT fk_approval_step FOREIGN KEY (step_id) REFERENCES workflow_steps(id) ON DELETE CASCADE,
    CONSTRAINT fk_approval_approver FOREIGN KEY (approver_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_workflow_organization ON workflows(organization_id, is_active);
CREATE INDEX IF NOT EXISTS idx_workflow_type ON workflows(workflow_type);
CREATE INDEX IF NOT EXISTS idx_step_workflow ON workflow_steps(workflow_id, step_order);
CREATE INDEX IF NOT EXISTS idx_request_organization ON requests(organization_id, status, submitted_at);
CREATE INDEX IF NOT EXISTS idx_request_requester ON requests(organization_id, requester_id, submitted_at);
CREATE INDEX IF NOT EXISTS idx_request_workflow ON requests(workflow_id, status);
CREATE INDEX IF NOT EXISTS idx_request_status ON requests(status, submitted_at);
CREATE INDEX IF NOT EXISTS idx_approval_request ON approvals(request_id, approved_at);
CREATE INDEX IF NOT EXISTS idx_approval_approver ON approvals(approver_id, approved_at);

-- Create triggers for updated_at
CREATE TRIGGER update_workflows_updated_at
    BEFORE UPDATE ON workflows
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_requests_updated_at
    BEFORE UPDATE ON requests
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Add comments
COMMENT ON TABLE workflows IS 'Workflow definitions with steps and SLA';
COMMENT ON TABLE workflow_steps IS 'Individual steps in a workflow';
COMMENT ON TABLE requests IS 'Approval requests with status tracking';
COMMENT ON TABLE approvals IS 'Approval actions and history';
COMMENT ON COLUMN requests.status IS 'Status: PENDING, IN_PROGRESS, APPROVED, REJECTED, CANCELLED';
COMMENT ON COLUMN approvals.action IS 'Action: APPROVE, REJECT, DELEGATE';

