-- Flyway Migration: Create idempotency key table
-- Version: 0 (runs before all other migrations)
-- Description: Table to store idempotency keys for ensuring request idempotency

CREATE TABLE IF NOT EXISTS idempotency_key (
    id BIGSERIAL PRIMARY KEY,
    idempotency_key VARCHAR(255) UNIQUE NOT NULL,
    organization_id BIGINT NOT NULL,
    request_hash VARCHAR(255) NOT NULL,
    http_method VARCHAR(10) NOT NULL,
    request_path VARCHAR(500) NOT NULL,
    response_status INTEGER NOT NULL,
    response_body JSONB,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_used_at TIMESTAMP
);

-- Indexes
CREATE INDEX idx_idempotency_key ON idempotency_key(idempotency_key);
CREATE INDEX idx_idempotency_org ON idempotency_key(organization_id, created_at);
CREATE INDEX idx_idempotency_expires ON idempotency_key(expires_at);

-- Comments
COMMENT ON TABLE idempotency_key IS 'Stores idempotency keys to ensure duplicate requests return the same response';
COMMENT ON COLUMN idempotency_key.idempotency_key IS 'Unique idempotency key provided by client';
COMMENT ON COLUMN idempotency_key.request_hash IS 'SHA-256 hash of the request body';
COMMENT ON COLUMN idempotency_key.response_body IS 'Cached response body in JSON format';
COMMENT ON COLUMN idempotency_key.expires_at IS 'When the idempotency key expires and can be reused';

