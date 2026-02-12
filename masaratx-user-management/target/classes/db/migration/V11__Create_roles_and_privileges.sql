-- Flyway Migration: Create Roles and Privileges with User-Role relationship
-- Version: 11
-- Description: Implements User -> Role -> Privilege hierarchy for RBAC

-- ============================================
-- Privileges table (system-wide permissions)
-- ============================================
CREATE TABLE IF NOT EXISTS privileges (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    resource VARCHAR(100) NOT NULL, -- e.g., "USER", "WORKFLOW", "REPORT"
    action VARCHAR(50) NOT NULL, -- e.g., "CREATE", "READ", "UPDATE", "DELETE", "APPROVE"
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by BIGINT
);

-- ============================================
-- Roles table (organization-specific roles)
-- ============================================
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    code VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by BIGINT,
    CONSTRAINT fk_role_organization FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,
    CONSTRAINT uk_role_org_code UNIQUE (organization_id, code)
);

-- ============================================
-- Role-Privilege junction table (many-to-many)
-- ============================================
CREATE TABLE IF NOT EXISTS role_privileges (
    role_id BIGINT NOT NULL,
    privilege_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, privilege_id),
    CONSTRAINT fk_role_priv_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_priv_privilege FOREIGN KEY (privilege_id) REFERENCES privileges(id) ON DELETE CASCADE
);

-- ============================================
-- Update Users table: Remove old role column
-- ============================================
-- Drop the old role column and its index (from V2 migration)
-- This column is replaced by the user_roles junction table
DROP INDEX IF EXISTS idx_user_role;
ALTER TABLE users DROP COLUMN IF EXISTS role;

-- ============================================
-- User-Role junction table (many-to-many)
-- ============================================
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Create indexes for user_roles
CREATE INDEX IF NOT EXISTS idx_user_roles_user ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_role ON user_roles(role_id);

-- ============================================
-- Indexes for Privileges
-- ============================================
CREATE INDEX IF NOT EXISTS idx_privilege_code ON privileges(code);
CREATE INDEX IF NOT EXISTS idx_privilege_resource ON privileges(resource);
CREATE INDEX IF NOT EXISTS idx_privilege_deleted ON privileges(deleted);

-- ============================================
-- Indexes for Roles
-- ============================================
CREATE INDEX IF NOT EXISTS idx_role_organization ON roles(organization_id);
CREATE INDEX IF NOT EXISTS idx_role_code ON roles(organization_id, code);
CREATE INDEX IF NOT EXISTS idx_role_deleted ON roles(deleted);

-- ============================================
-- Triggers for updated_at columns
-- ============================================
CREATE TRIGGER update_privileges_updated_at
    BEFORE UPDATE ON privileges
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_roles_updated_at
    BEFORE UPDATE ON roles
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ============================================
-- Comments for documentation
-- ============================================
COMMENT ON TABLE privileges IS 'System-wide privileges/permissions that can be assigned to roles';
COMMENT ON TABLE roles IS 'Organization-specific roles that group privileges together';
COMMENT ON TABLE role_privileges IS 'Many-to-many relationship between roles and privileges';
COMMENT ON TABLE user_roles IS 'Many-to-many relationship between users and roles - users can have multiple roles';
COMMENT ON COLUMN privileges.code IS 'Unique privilege code (e.g., USER_CREATE, WORKFLOW_APPROVE)';
COMMENT ON COLUMN privileges.resource IS 'Resource type the privilege applies to (e.g., USER, WORKFLOW, REPORT)';
COMMENT ON COLUMN privileges.action IS 'Action type (e.g., CREATE, READ, UPDATE, DELETE, APPROVE)';
COMMENT ON COLUMN roles.code IS 'Unique role code within an organization (e.g., ADMIN, MANAGER, EMPLOYEE)';
