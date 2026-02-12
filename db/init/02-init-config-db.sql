-- masaratx Platform Config Database Initialization Script
-- This script sets up the config database structure

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm"; -- For text search

-- Create schema if not exists
CREATE SCHEMA IF NOT EXISTS public;

-- Grant necessary permissions on database
GRANT ALL PRIVILEGES ON DATABASE masaratx_config_db TO masaratx_user;

-- Grant schema permissions
GRANT ALL PRIVILEGES ON SCHEMA public TO masaratx_user;
GRANT USAGE ON SCHEMA public TO masaratx_user;

-- Grant permissions on existing objects (if any)
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO masaratx_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO masaratx_user;
GRANT ALL PRIVILEGES ON ALL FUNCTIONS IN SCHEMA public TO masaratx_user;

-- Set default privileges for future objects
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO masaratx_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO masaratx_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON FUNCTIONS TO masaratx_user;

-- Create function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create config_properties table for Spring Cloud Config Server (JDBC backend)
-- Note: "key" is a reserved word in PostgreSQL, so it must be quoted
CREATE TABLE IF NOT EXISTS config_properties (
    id BIGSERIAL PRIMARY KEY,
    application VARCHAR(255) NOT NULL,
    profile VARCHAR(255) NOT NULL,
    label VARCHAR(255) DEFAULT 'master',
    "key" VARCHAR(255) NOT NULL,
    value TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(application, profile, label, "key")
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_config_properties_app_profile_label 
    ON config_properties(application, profile, label);

-- Grant permissions on config_properties table
GRANT ALL PRIVILEGES ON TABLE config_properties TO masaratx_user;
GRANT ALL PRIVILEGES ON SEQUENCE config_properties_id_seq TO masaratx_user;

-- Create trigger to update updated_at timestamp
CREATE TRIGGER update_config_properties_updated_at
    BEFORE UPDATE ON config_properties
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Comments for documentation
COMMENT ON DATABASE masaratx_config_db IS 'Configuration database for masaratx platform central config server';
COMMENT ON TABLE config_properties IS 'Spring Cloud Config Server properties stored in JDBC backend';
COMMENT ON COLUMN config_properties.application IS 'Application name (e.g., masaratx-gateway, masaratx-auth)';
COMMENT ON COLUMN config_properties.profile IS 'Spring profile (e.g., dev, prod, default)';
COMMENT ON COLUMN config_properties.label IS 'Configuration label/version (default: master)';
COMMENT ON COLUMN config_properties.key IS 'Configuration property key';
COMMENT ON COLUMN config_properties.value IS 'Configuration property value';

