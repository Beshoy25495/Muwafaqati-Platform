-- masaratx Platform Database Initialization Script
-- This script sets up the initial database structure for CDC
-- Note: PostgreSQL server configuration (wal_level, max_replication_slots, etc.) 
-- is handled via command-line arguments in docker-compose.yml
-- Note: The user masaratx_user is created automatically by PostgreSQL via POSTGRES_USER env var

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm"; -- For text search

-- Create schema if not exists
CREATE SCHEMA IF NOT EXISTS public;

-- Grant replication permissions (required for Debezium CDC)
-- The user should already exist from POSTGRES_USER, but we ensure it has replication
DO $$
BEGIN
    IF EXISTS (SELECT FROM pg_catalog.pg_user WHERE usename = 'masaratx_user') THEN
        ALTER USER masaratx_user WITH REPLICATION;
    ELSE
        RAISE EXCEPTION 'User masaratx_user does not exist. Check POSTGRES_USER environment variable.';
    END IF;
END
$$;

-- Grant necessary permissions on database
GRANT ALL PRIVILEGES ON DATABASE masaratx_db TO masaratx_user;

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

-- Create function to update updated_at timestamp (useful for future tables)
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Grant execute permission on the function
GRANT EXECUTE ON FUNCTION update_updated_at_column() TO masaratx_user;

-- Comments for documentation
COMMENT ON FUNCTION update_updated_at_column() IS 'Trigger function to automatically update updated_at timestamp on row updates';
