-- Flyway Migration: Create report definition and execution tables
-- Version: 9
-- Description: Tables for report definitions and execution history

-- Report Definition table
CREATE TABLE IF NOT EXISTS report_definition (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    code VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    category VARCHAR(50) NOT NULL,
    data_source_type VARCHAR(50) NOT NULL,
    query_sql TEXT,
    api_endpoint VARCHAR(500),
    parameters_json JSONB,
    columns_json JSONB,
    formatting_json JSONB,
    is_scheduled BOOLEAN NOT NULL DEFAULT FALSE,
    schedule_cron VARCHAR(100),
    default_format VARCHAR(20) NOT NULL DEFAULT 'PDF',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Report Execution table
CREATE TABLE IF NOT EXISTS report_execution (
    id BIGSERIAL PRIMARY KEY,
    report_definition_id BIGINT NOT NULL,
    organization_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    export_format VARCHAR(20) NOT NULL,
    parameters_json JSONB,
    file_path VARCHAR(500),
    file_size BIGINT,
    row_count INTEGER,
    executed_by BIGINT NOT NULL,
    executed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    error_message TEXT,
    execution_time_ms BIGINT,
    CONSTRAINT fk_exec_report_def FOREIGN KEY (report_definition_id) REFERENCES report_definition(id) ON DELETE CASCADE
);

-- Indexes
CREATE INDEX idx_report_code ON report_definition(code);
CREATE INDEX idx_report_category ON report_definition(category);
CREATE INDEX idx_report_org ON report_definition(organization_id);
CREATE INDEX idx_report_deleted ON report_definition(deleted);
CREATE INDEX idx_exec_report ON report_execution(report_definition_id, executed_at);
CREATE INDEX idx_exec_org ON report_execution(organization_id);
CREATE INDEX idx_exec_status ON report_execution(status);
CREATE INDEX idx_exec_user ON report_execution(executed_by);

-- Comments
COMMENT ON TABLE report_definition IS 'Report definitions/templates';
COMMENT ON TABLE report_execution IS 'Report execution history';
COMMENT ON COLUMN report_definition.code IS 'Unique report code identifier';
COMMENT ON COLUMN report_definition.category IS 'Report category: USER_ANALYTICS, WORKFLOW_ANALYTICS, etc.';
COMMENT ON COLUMN report_definition.data_source_type IS 'Data source: SQL, REST_API, CUSTOM';
COMMENT ON COLUMN report_definition.query_sql IS 'SQL query for database reports';
COMMENT ON COLUMN report_definition.parameters_json IS 'Report parameters definition in JSON';
COMMENT ON COLUMN report_definition.columns_json IS 'Column definitions in JSON';
COMMENT ON COLUMN report_execution.status IS 'Status: PENDING, IN_PROGRESS, COMPLETED, FAILED, CANCELLED';
COMMENT ON COLUMN report_execution.export_format IS 'Export format: PDF, EXCEL, CSV, JSON';

