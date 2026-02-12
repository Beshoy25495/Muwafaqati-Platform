-- Flyway Migration: Create complete tenant hierarchy and users
-- Version: 1
-- Description: Creates Portal -> Organization -> Branch hierarchy and Users table
-- This replaces the old companies/users structure with the correct hierarchy

-- ============================================
-- Portals table (companies that subscribe to masaratx Platform)
-- ============================================
CREATE TABLE IF NOT EXISTS portals (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    domain VARCHAR(100) UNIQUE,
    subscription_tier VARCHAR(50) DEFAULT 'BASIC',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    max_users INTEGER,
    subscription_start TIMESTAMP,
    subscription_end TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    -- Soft delete fields (from SoftDeletable)
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by BIGINT
);

-- ============================================
-- Organizations table (belongs to a portal)
-- ============================================
CREATE TABLE IF NOT EXISTS organizations (
    id BIGSERIAL PRIMARY KEY,
    portal_id BIGINT NOT NULL,
    code VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    subscription_plan VARCHAR(50) DEFAULT 'BASIC',
    subscription_end TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    -- Soft delete fields (from SoftDeletable)
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by BIGINT,
    CONSTRAINT fk_org_portal FOREIGN KEY (portal_id) REFERENCES portals(id) ON DELETE CASCADE,
    CONSTRAINT uk_org_portal_code UNIQUE (portal_id, code)
);

-- ============================================
-- Branches table (belongs to an organization)
-- ============================================
CREATE TABLE IF NOT EXISTS branches (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    code VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    -- Soft delete fields (from SoftDeletable)
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by BIGINT,
    CONSTRAINT fk_branch_organization FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,
    CONSTRAINT uk_branch_org_code UNIQUE (organization_id, code)
);

-- ============================================
-- Users table (belongs to portal, organization, and optionally branch)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    portal_id BIGINT NOT NULL,
    organization_id BIGINT NOT NULL,
    branch_id BIGINT,
    username VARCHAR(100),
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    role VARCHAR(50) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    -- Soft delete fields (from SoftDeletable)
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by BIGINT,
    -- Foreign keys
    CONSTRAINT fk_user_portal FOREIGN KEY (portal_id) REFERENCES portals(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_organization FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE SET NULL,
    -- Unique constraints
    CONSTRAINT uk_user_org_email UNIQUE (organization_id, email),
    CONSTRAINT uk_user_org_username UNIQUE (organization_id, username)
);

-- ============================================
-- Indexes for Portals
-- ============================================
CREATE INDEX IF NOT EXISTS idx_portal_domain ON portals(domain);
CREATE INDEX IF NOT EXISTS idx_portal_active ON portals(is_active);
CREATE INDEX IF NOT EXISTS idx_portal_deleted ON portals(deleted);

-- ============================================
-- Indexes for Organizations
-- ============================================
CREATE INDEX IF NOT EXISTS idx_org_portal ON organizations(portal_id);
CREATE INDEX IF NOT EXISTS idx_org_code ON organizations(portal_id, code);
CREATE INDEX IF NOT EXISTS idx_org_deleted ON organizations(deleted);

-- ============================================
-- Indexes for Branches
-- ============================================
CREATE INDEX IF NOT EXISTS idx_branch_organization ON branches(organization_id);
CREATE INDEX IF NOT EXISTS idx_branch_code ON branches(organization_id, code);
CREATE INDEX IF NOT EXISTS idx_branch_deleted ON branches(deleted);

-- ============================================
-- Indexes for Users
-- ============================================
CREATE INDEX IF NOT EXISTS idx_user_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_user_branch ON users(branch_id);
CREATE INDEX IF NOT EXISTS idx_user_organization ON users(organization_id);
CREATE INDEX IF NOT EXISTS idx_user_portal ON users(portal_id);
CREATE INDEX IF NOT EXISTS idx_user_deleted ON users(deleted);
CREATE INDEX IF NOT EXISTS idx_user_role ON users(organization_id, role);

-- ============================================
-- Function to update updated_at timestamp
-- ============================================
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- ============================================
-- Triggers for updated_at
-- ============================================
CREATE TRIGGER update_portals_updated_at
    BEFORE UPDATE ON portals
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_organizations_updated_at
    BEFORE UPDATE ON organizations
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_branches_updated_at
    BEFORE UPDATE ON branches
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ============================================
-- Comments
-- ============================================
COMMENT ON TABLE portals IS 'Portals (companies that subscribe to masaratx Platform). Hierarchy: Portal -> Organization -> Branch -> User';
COMMENT ON TABLE organizations IS 'Organizations within a portal (at least one per portal)';
COMMENT ON TABLE branches IS 'Branches within organizations (e.g., HR, IT, Finance)';
COMMENT ON TABLE users IS 'User accounts with role-based access and multi-tenant support';

COMMENT ON COLUMN portals.subscription_tier IS 'Subscription tier: FREE, BASIC, PROFESSIONAL, ENTERPRISE';
COMMENT ON COLUMN portals.max_users IS 'Maximum number of users allowed for this portal';
COMMENT ON COLUMN organizations.status IS 'Organization status: ACTIVE, SUSPENDED, INACTIVE';
COMMENT ON COLUMN organizations.subscription_plan IS 'Subscription plan: FREE, BASIC, PROFESSIONAL, ENTERPRISE';
COMMENT ON COLUMN users.role IS 'User role: ADMIN, MANAGER, APPROVER, EMPLOYEE';
COMMENT ON COLUMN users.portal_id IS 'Portal ID for multi-tenant isolation';
COMMENT ON COLUMN users.organization_id IS 'Organization ID within the portal';
COMMENT ON COLUMN users.branch_id IS 'Branch ID - Users can belong to a specific branch (optional)';
COMMENT ON COLUMN users.username IS 'Username for login (unique per organization)';
COMMENT ON COLUMN users.email IS 'Email address (unique per organization)';

