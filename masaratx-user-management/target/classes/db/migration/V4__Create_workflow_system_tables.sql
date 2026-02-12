-- Flyway Migration: Create comprehensive workflow system tables
-- Version: 4
-- Description: Design Time (Definitions) and Runtime (Instances) workflow system

-- ============================================
-- ORGANIZATION & USER
-- ============================================

-- Organization table
CREATE TABLE IF NOT EXISTS organization (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    subscription_plan VARCHAR(50),
    subscription_end TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_workflow_org_code ON organization(code);

-- User Account table
--CREATE TABLE IF NOT EXISTS user_account (
--    id BIGINT PRIMARY KEY,
--    username VARCHAR(255) NOT NULL,
--    role VARCHAR(50) NOT NULL,
--    organization_id BIGINT NOT NULL,
--    CONSTRAINT fk_user_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE
--);
--
--CREATE INDEX idx_user_org ON user_account(organization_id);

-- ============================================
-- DESIGN TIME (DEFINITIONS)
-- ============================================

-- Workflow Definition table
CREATE TABLE IF NOT EXISTS workflow_def (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    code VARCHAR(255) NOT NULL,
    name VARCHAR(255),
    version INTEGER DEFAULT 1,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    parent_workflow_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wf_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_wf_parent FOREIGN KEY (parent_workflow_id) REFERENCES workflow_def(id) ON DELETE SET NULL,
    CONSTRAINT uk_wf_org_code UNIQUE (organization_id, code)
);

CREATE INDEX IF NOT EXISTS idx_wf_org_code ON workflow_def(organization_id, code);
CREATE INDEX IF NOT EXISTS idx_wf_status ON workflow_def(status);

-- Workflow Step Definition table
CREATE TABLE IF NOT EXISTS workflow_step_def (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    workflow_def_id BIGINT NOT NULL,
    step_code VARCHAR(255) NOT NULL,
    name VARCHAR(255),
    step_order INTEGER NOT NULL,
    approver_type VARCHAR(50),
    approver_value VARCHAR(255),
    is_child_workflow BOOLEAN DEFAULT FALSE,
    child_workflow_code VARCHAR(255),
    sla_hours INTEGER,
    parallel_group VARCHAR(255),
    conditions_json JSONB,
    attachments_json JSONB,
    CONSTRAINT fk_step_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_step_wf FOREIGN KEY (workflow_def_id) REFERENCES workflow_def(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_step_wf ON workflow_step_def(workflow_def_id, step_order);
CREATE INDEX IF NOT EXISTS idx_step_org ON workflow_step_def(organization_id);

-- Workflow Action Definition table
CREATE TABLE IF NOT EXISTS workflow_action_def (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    step_def_id BIGINT NOT NULL,
    action_code VARCHAR(255) NOT NULL,
    display_name VARCHAR(255),
    action_type VARCHAR(50),
    next_step_strategy VARCHAR(255),
    requires_comment BOOLEAN DEFAULT FALSE,
    requires_attachment BOOLEAN DEFAULT FALSE,
    display_order INTEGER,
    conditions_json JSONB,
    business_logic_json JSONB,
    CONSTRAINT fk_action_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_action_step FOREIGN KEY (step_def_id) REFERENCES workflow_step_def(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_action_step ON workflow_action_def(step_def_id);
CREATE INDEX IF NOT EXISTS idx_action_org ON workflow_action_def(organization_id);

-- Workflow View Definition table
CREATE TABLE IF NOT EXISTS workflow_view_def (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    workflow_def_id BIGINT NOT NULL,
    view_type VARCHAR(50) NOT NULL,
    ui_schema_json JSONB,
    active BOOLEAN DEFAULT TRUE,
    CONSTRAINT fk_view_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_view_wf FOREIGN KEY (workflow_def_id) REFERENCES workflow_def(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_view_wf ON workflow_view_def(workflow_def_id);
CREATE INDEX IF NOT EXISTS idx_view_org ON workflow_view_def(organization_id);

-- Workflow Listener table
CREATE TABLE IF NOT EXISTS workflow_listener (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    workflow_def_id BIGINT NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    action_code VARCHAR(255),
    listener_type VARCHAR(50) NOT NULL,
    conditions_json JSONB,
    config_json JSONB,
    enabled BOOLEAN DEFAULT TRUE,
    CONSTRAINT fk_listener_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_listener_wf FOREIGN KEY (workflow_def_id) REFERENCES workflow_def(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_listener_wf ON workflow_listener(workflow_def_id);
CREATE INDEX IF NOT EXISTS idx_listener_org ON workflow_listener(organization_id);

-- ============================================
-- RUNTIME (INSTANCES)
-- ============================================

-- Workflow Instance table
CREATE TABLE IF NOT EXISTS workflow_instance (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    workflow_def_id BIGINT NOT NULL,
    parent_instance_id BIGINT,
    status VARCHAR(50) NOT NULL DEFAULT 'IN_PROGRESS',
    data JSONB,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    CONSTRAINT fk_inst_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_inst_wf FOREIGN KEY (workflow_def_id) REFERENCES workflow_def(id) ON DELETE CASCADE,
    CONSTRAINT fk_inst_parent FOREIGN KEY (parent_instance_id) REFERENCES workflow_instance(id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_inst_wf ON workflow_instance(workflow_def_id, status);
CREATE INDEX IF NOT EXISTS idx_inst_org ON workflow_instance(organization_id, status);
CREATE INDEX IF NOT EXISTS idx_inst_parent ON workflow_instance(parent_instance_id);

-- Step Instance table
CREATE TABLE IF NOT EXISTS step_instance (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    workflow_instance_id BIGINT NOT NULL,
    step_def_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    assigned_to BIGINT,
    parallel_group VARCHAR(255),
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    CONSTRAINT fk_step_inst_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_step_inst_wf FOREIGN KEY (workflow_instance_id) REFERENCES workflow_instance(id) ON DELETE CASCADE,
    CONSTRAINT fk_step_inst_def FOREIGN KEY (step_def_id) REFERENCES workflow_step_def(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_step_inst_wf ON step_instance(workflow_instance_id, status);
CREATE INDEX IF NOT EXISTS idx_step_inst_def ON step_instance(step_def_id);
CREATE INDEX IF NOT EXISTS idx_step_inst_org ON step_instance(organization_id);
CREATE INDEX IF NOT EXISTS idx_step_inst_assigned ON step_instance(assigned_to, status);

-- Step Action Instance table
CREATE TABLE IF NOT EXISTS step_action_instance (
    id BIGSERIAL PRIMARY KEY,
    step_instance_id BIGINT NOT NULL,
    action_code VARCHAR(255) NOT NULL,
    actor_id BIGINT NOT NULL,
    comment TEXT,
    payload_json JSONB,
    action_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_action_inst_step FOREIGN KEY (step_instance_id) REFERENCES step_instance(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_action_inst_step ON step_action_instance(step_instance_id);
CREATE INDEX IF NOT EXISTS idx_action_inst_actor ON step_action_instance(actor_id, action_time);

-- ============================================
-- SUPPORT / AUDIT
-- ============================================

-- Attachment table
CREATE TABLE IF NOT EXISTS attachment (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    workflow_instance_id BIGINT,
    step_instance_id BIGINT,
    filename VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100),
    size BIGINT,
    mandatory BOOLEAN DEFAULT FALSE,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attach_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_attach_wf FOREIGN KEY (workflow_instance_id) REFERENCES workflow_instance(id) ON DELETE CASCADE,
    CONSTRAINT fk_attach_step FOREIGN KEY (step_instance_id) REFERENCES step_instance(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_attach_wf ON attachment(workflow_instance_id);
CREATE INDEX IF NOT EXISTS idx_attach_step ON attachment(step_instance_id);
CREATE INDEX IF NOT EXISTS idx_attach_org ON attachment(organization_id);

-- Timeline Event table
CREATE TABLE IF NOT EXISTS timeline_event (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    workflow_instance_id BIGINT NOT NULL,
    step_instance_id BIGINT,
    event_type VARCHAR(50) NOT NULL,
    action_code VARCHAR(255),
    actor_id BIGINT,
    message TEXT,
    metadata_json JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_timeline_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_timeline_wf FOREIGN KEY (workflow_instance_id) REFERENCES workflow_instance(id) ON DELETE CASCADE,
    CONSTRAINT fk_timeline_step FOREIGN KEY (step_instance_id) REFERENCES step_instance(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_timeline_wf ON timeline_event(workflow_instance_id, created_at);
CREATE INDEX IF NOT EXISTS idx_timeline_step ON timeline_event(step_instance_id);
CREATE INDEX IF NOT EXISTS idx_timeline_org ON timeline_event(organization_id);
CREATE INDEX IF NOT EXISTS idx_timeline_event ON timeline_event(event_type, created_at);

-- ============================================
-- COMMENTS
-- ============================================

COMMENT ON TABLE organization IS 'Organization/Tenant table';
--COMMENT ON TABLE user_account IS 'User accounts linked to organizations';
COMMENT ON TABLE workflow_def IS 'Workflow definitions (Design Time)';
COMMENT ON TABLE workflow_step_def IS 'Workflow step definitions';
COMMENT ON TABLE workflow_action_def IS 'Workflow action definitions';
COMMENT ON TABLE workflow_view_def IS 'Dynamic UI view definitions';
COMMENT ON TABLE workflow_listener IS 'Event listeners for workflows';
COMMENT ON TABLE workflow_instance IS 'Workflow execution instances (Runtime)';
COMMENT ON TABLE step_instance IS 'Step execution instances';
COMMENT ON TABLE step_action_instance IS 'Action execution history';
COMMENT ON TABLE attachment IS 'File attachments for workflows and steps';
COMMENT ON TABLE timeline_event IS 'Timeline events for audit and tracking';

COMMENT ON COLUMN workflow_instance.status IS 'Status: IN_PROGRESS, APPROVED, REJECTED, CANCELLED, PENDING';
COMMENT ON COLUMN step_instance.status IS 'Status: PENDING, IN_PROGRESS, COMPLETED, SKIPPED, CANCELLED';
COMMENT ON COLUMN workflow_def.status IS 'Status: ACTIVE, INACTIVE, DRAFT';
COMMENT ON COLUMN organization.status IS 'Status: ACTIVE, SUSPENDED, INACTIVE';

