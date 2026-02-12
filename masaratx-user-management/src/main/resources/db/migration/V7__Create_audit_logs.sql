-- Flyway Migration: Create audit logs table
-- Version: 7

-- Audit Logs table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT,
    user_id BIGINT,
    action_type VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id BIGINT,
    http_method VARCHAR(10),
    request_url TEXT,
    request_path VARCHAR(500),
    request_query_string TEXT,
    request_body TEXT,
    request_headers JSONB,
    response_status INTEGER,
    response_body TEXT,
    response_headers JSONB,
    ip_address VARCHAR(45),
    user_agent TEXT,
    session_id VARCHAR(255),
    correlation_id VARCHAR(255),
    duration_ms BIGINT,
    error_message TEXT,
    error_stack_trace TEXT,
    details JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE SET NULL,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Create indexes for performance
CREATE INDEX idx_audit_logs_branch ON audit_logs(branch_id, created_at DESC);
CREATE INDEX idx_audit_logs_user ON audit_logs(user_id, created_at DESC);
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_action ON audit_logs(action_type, created_at DESC);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at DESC);
CREATE INDEX idx_audit_logs_http_method ON audit_logs(http_method, created_at DESC);
CREATE INDEX idx_audit_logs_request_path ON audit_logs(request_path, created_at DESC);
CREATE INDEX idx_audit_logs_response_status ON audit_logs(response_status, created_at DESC);
CREATE INDEX idx_audit_logs_correlation_id ON audit_logs(correlation_id);
CREATE INDEX idx_audit_logs_session_id ON audit_logs(session_id);

-- Create index for JSONB fields (for specific queries)
CREATE INDEX idx_audit_logs_details_gin ON audit_logs USING GIN (details);
CREATE INDEX idx_audit_logs_request_headers_gin ON audit_logs USING GIN (request_headers);
CREATE INDEX idx_audit_logs_response_headers_gin ON audit_logs USING GIN (response_headers);

-- Add comments
COMMENT ON TABLE audit_logs IS 'Complete audit trail for compliance and reporting';
COMMENT ON COLUMN audit_logs.action_type IS 'Action type: HTTP_REQUEST, LOGIN, CREATE_REQUEST, APPROVE, REJECT, etc.';
COMMENT ON COLUMN audit_logs.entity_type IS 'Entity type: REQUEST, WORKFLOW, USER, etc.';
COMMENT ON COLUMN audit_logs.details IS 'Additional details in JSON format';
COMMENT ON COLUMN audit_logs.request_headers IS 'HTTP request headers in JSON format';
COMMENT ON COLUMN audit_logs.response_headers IS 'HTTP response headers in JSON format';
COMMENT ON COLUMN audit_logs.correlation_id IS 'Correlation ID for tracing requests across services';
COMMENT ON COLUMN audit_logs.duration_ms IS 'Request processing duration in milliseconds';

