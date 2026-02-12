-- Flyway Migration: Add device type and device name to audit logs
-- Version: 8

-- Add device_type and device_name columns
ALTER TABLE audit_logs
    ADD COLUMN IF NOT EXISTS device_type VARCHAR(50),
    ADD COLUMN IF NOT EXISTS device_name VARCHAR(255);

-- Create index for device_type
CREATE INDEX IF NOT EXISTS idx_audit_logs_device_type ON audit_logs(device_type, created_at DESC);

-- Add comments
COMMENT ON COLUMN audit_logs.device_type IS 'Device type: DESKTOP, MOBILE, TABLET, UNKNOWN';
COMMENT ON COLUMN audit_logs.device_name IS 'Device name/model extracted from User-Agent';

