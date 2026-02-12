-- Flyway Migration: Create file management tables
-- Version: 10

-- File Metadata table
CREATE TABLE IF NOT EXISTS file_metadata (
    id BIGSERIAL PRIMARY KEY,
    portal_id BIGINT NOT NULL,
    organization_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    content_type VARCHAR(100),
    file_extension VARCHAR(50),
    s3_bucket VARCHAR(255),
    s3_key VARCHAR(500),
    storage_type VARCHAR(50) DEFAULT 'S3',
    upload_status VARCHAR(50) DEFAULT 'UPLOADING',
    uploaded_by BIGINT NOT NULL,
    entity_type VARCHAR(100),  -- e.g., WORKFLOW, USER, DOCUMENT
    entity_id BIGINT,          -- ID of the related entity
    tags TEXT[],               -- Array of tags for categorization
    description TEXT,
    is_public BOOLEAN DEFAULT FALSE,
    download_count INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP,
    CONSTRAINT fk_file_portal FOREIGN KEY (portal_id) REFERENCES portals(id) ON DELETE CASCADE,
    CONSTRAINT fk_file_organization FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_file_portal ON file_metadata(portal_id);
CREATE INDEX idx_file_organization ON file_metadata(organization_id);
CREATE INDEX idx_file_entity ON file_metadata(entity_type, entity_id);
CREATE INDEX idx_file_uploaded_by ON file_metadata(uploaded_by);
CREATE INDEX idx_file_status ON file_metadata(upload_status);
CREATE INDEX idx_file_created_at ON file_metadata(created_at);
CREATE INDEX idx_file_deleted ON file_metadata(deleted);

-- File Version table (for versioning support)
CREATE TABLE IF NOT EXISTS file_version (
    id BIGSERIAL PRIMARY KEY,
    file_metadata_id BIGINT NOT NULL,
    version_number INTEGER NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    s3_key VARCHAR(500),
    file_size BIGINT NOT NULL,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_version_file FOREIGN KEY (file_metadata_id) REFERENCES file_metadata(id) ON DELETE CASCADE,
    CONSTRAINT uk_file_version UNIQUE (file_metadata_id, version_number)
);

CREATE INDEX idx_version_file ON file_version(file_metadata_id);

-- File Access Log table (for audit)
CREATE TABLE IF NOT EXISTS file_access_log (
    id BIGSERIAL PRIMARY KEY,
    file_metadata_id BIGINT NOT NULL,
    accessed_by BIGINT NOT NULL,
    access_type VARCHAR(50) NOT NULL,  -- DOWNLOAD, VIEW, DELETE, UPLOAD
    ip_address VARCHAR(50),
    user_agent TEXT,
    accessed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_access_file FOREIGN KEY (file_metadata_id) REFERENCES file_metadata(id) ON DELETE CASCADE
);

CREATE INDEX idx_access_file ON file_access_log(file_metadata_id);
CREATE INDEX idx_access_user ON file_access_log(accessed_by);
CREATE INDEX idx_access_type ON file_access_log(access_type);
CREATE INDEX idx_access_date ON file_access_log(accessed_at);

-- Add comments
COMMENT ON TABLE file_metadata IS 'File metadata and storage information';
COMMENT ON TABLE file_version IS 'File version history';
COMMENT ON TABLE file_access_log IS 'File access audit log';
COMMENT ON COLUMN file_metadata.storage_type IS 'Storage type: S3 or LOCAL';
COMMENT ON COLUMN file_metadata.upload_status IS 'Status: UPLOADING, COMPLETED, FAILED, DELETED';

