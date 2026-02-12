-- Flyway Migration: Create config properties table for Spring Cloud Config Server
-- Version: 1

-- Config Properties table for DB-based configuration
CREATE TABLE IF NOT EXISTS config_properties (
    id BIGSERIAL PRIMARY KEY,
    application VARCHAR(255) NOT NULL,
    profile VARCHAR(255) NOT NULL DEFAULT 'default',
    label VARCHAR(255) NOT NULL DEFAULT 'master',
    key VARCHAR(255) NOT NULL,
    value TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_config_properties UNIQUE (application, profile, label, key)
);

-- Create indexes
CREATE INDEX idx_config_app_profile ON config_properties(application, profile, label);

-- Create trigger for updated_at
CREATE TRIGGER update_config_properties_updated_at
    BEFORE UPDATE ON config_properties
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Insert default configurations
INSERT INTO config_properties (application, profile, label, key, value) VALUES
('masaratx-gateway', 'default', 'master', 'server.port', '8080'),
('masaratx-auth', 'default', 'master', 'server.port', '8081'),
('masaratx-user-management', 'default', 'master', 'server.port', '8082'),
('masaratx-workflow', 'default', 'master', 'server.port', '8083'),
('masaratx-audit', 'default', 'master', 'server.port', '8084'),
('masaratx-report', 'default', 'master', 'server.port', '8085')
ON CONFLICT (application, profile, label, key) DO NOTHING;

-- Add comments
COMMENT ON TABLE config_properties IS 'Centralized configuration properties for all services';
COMMENT ON COLUMN config_properties.application IS 'Application name (service name)';
COMMENT ON COLUMN config_properties.profile IS 'Spring profile (default, dev, prod, etc.)';
COMMENT ON COLUMN config_properties.label IS 'Configuration label/branch';

