-- Flyway Migration: Add portal_id to workflow organization table
-- Version: 6
-- Description: Add portal_id to organization table to support multi-tenant architecture

-- Add portal_id column to organization table
ALTER TABLE organization
    ADD COLUMN IF NOT EXISTS portal_id BIGINT;

-- Update existing organizations to have a default portal_id (if any exist)
-- Note: This assumes there's at least one portal. Adjust as needed.
-- UPDATE organization SET portal_id = (SELECT id FROM portals LIMIT 1) WHERE portal_id IS NULL;

-- Make portal_id NOT NULL after data migration
-- ALTER TABLE organization ALTER COLUMN portal_id SET NOT NULL;

-- Add foreign key constraint to portals table (if portals table exists in this schema)
-- If portals table is in a different schema/database, you may need to handle this differently
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint 
        WHERE conname = 'fk_org_portal' 
        AND conrelid = 'organization'::regclass
    ) THEN
        -- Only add FK if portals table exists
        IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'portals') THEN
            ALTER TABLE organization
                ADD CONSTRAINT fk_org_portal FOREIGN KEY (portal_id) REFERENCES portals(id) ON DELETE CASCADE;
        END IF;
    END IF;
END $$;

-- Drop the old unique constraint on code
ALTER TABLE organization DROP CONSTRAINT IF EXISTS organization_code_key;

-- Add new unique constraint: code must be unique per portal (only if it doesn't exist)
-- Note: Using different name to avoid conflict with organizations table constraint
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint 
        WHERE conname = 'uk_workflow_org_portal_code' 
        AND conrelid = 'organization'::regclass
    ) THEN
        ALTER TABLE organization
            ADD CONSTRAINT uk_workflow_org_portal_code UNIQUE (portal_id, code);
    END IF;
END $$;

-- Update indexes
DROP INDEX IF EXISTS idx_org_code;
CREATE INDEX IF NOT EXISTS idx_org_portal ON organization(portal_id);
CREATE INDEX IF NOT EXISTS idx_org_code ON organization(portal_id, code);

-- Add comment
COMMENT ON COLUMN organization.portal_id IS 'Portal ID for multi-tenant isolation';

