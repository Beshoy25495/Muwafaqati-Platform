-- Flyway Migration: Insert ready-to-use workflow templates
-- Version: 5
-- Description: Pre-configured workflow templates for common business processes

-- First, create a system organization for templates (if not exists)
-- Templates will be available for all organizations to copy
INSERT INTO organization (code, name, status, subscription_plan, created_at)
SELECT 'SYSTEM_TEMPLATES', 'System Templates', 'ACTIVE', 'ENTERPRISE', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM organization WHERE code = 'SYSTEM_TEMPLATES');

-- Get the system templates organization ID and insert templates
DO $$
DECLARE
    template_org_id BIGINT;
    leave_wf_id BIGINT;
    expense_wf_id BIGINT;
    po_wf_id BIGINT;
    discount_wf_id BIGINT;
    hiring_wf_id BIGINT;
BEGIN
    SELECT id INTO template_org_id FROM organization WHERE code = 'SYSTEM_TEMPLATES';

    -- ============================================
    -- 1. LEAVE REQUEST TEMPLATE (طلب إجازة)
    -- ============================================
    IF NOT EXISTS (SELECT 1 FROM workflow_def WHERE code = 'LEAVE_REQUEST' AND organization_id = template_org_id) THEN
        INSERT INTO workflow_def (organization_id, code, name, version, status, created_at)
        VALUES (template_org_id, 'LEAVE_REQUEST', 'Leave Request', 1, 'ACTIVE', CURRENT_TIMESTAMP)
        RETURNING id INTO leave_wf_id;

        -- Steps for Leave Request
        INSERT INTO workflow_step_def (organization_id, workflow_def_id, step_code, name, step_order, approver_type, approver_value, sla_hours)
        VALUES
            (template_org_id, leave_wf_id, 'SUBMIT', 'Submit Request', 1, 'ROLE', 'EMPLOYEE', NULL),
            (template_org_id, leave_wf_id, 'MANAGER_APPROVAL', 'Manager Approval', 2, 'ROLE', 'MANAGER', 24),
            (template_org_id, leave_wf_id, 'HR_APPROVAL', 'HR Approval', 3, 'ROLE', 'HR', 48),
            (template_org_id, leave_wf_id, 'FINAL_APPROVAL', 'Final Approval', 4, 'ROLE', 'ADMIN', 72);
    END IF;

    -- ============================================
    -- 2. EXPENSE APPROVAL TEMPLATE (موافقة على المصروفات)
    -- ============================================
    IF NOT EXISTS (SELECT 1 FROM workflow_def WHERE code = 'EXPENSE_APPROVAL' AND organization_id = template_org_id) THEN
        INSERT INTO workflow_def (organization_id, code, name, version, status, created_at)
        VALUES (template_org_id, 'EXPENSE_APPROVAL', 'Expense Approval', 1, 'ACTIVE', CURRENT_TIMESTAMP)
        RETURNING id INTO expense_wf_id;

        INSERT INTO workflow_step_def (organization_id, workflow_def_id, step_code, name, step_order, approver_type, approver_value, sla_hours)
        VALUES
            (template_org_id, expense_wf_id, 'SUBMIT', 'Submit Expense', 1, 'ROLE', 'EMPLOYEE', NULL),
            (template_org_id, expense_wf_id, 'MANAGER_REVIEW', 'Manager Review', 2, 'ROLE', 'MANAGER', 24),
            (template_org_id, expense_wf_id, 'FINANCE_APPROVAL', 'Finance Approval', 3, 'ROLE', 'FINANCE', 48),
            (template_org_id, expense_wf_id, 'CFO_APPROVAL', 'CFO Approval', 4, 'ROLE', 'CFO', 72);
    END IF;

    -- ============================================
    -- 3. PURCHASE ORDER TEMPLATE (أمر شراء)
    -- ============================================
    IF NOT EXISTS (SELECT 1 FROM workflow_def WHERE code = 'PURCHASE_ORDER' AND organization_id = template_org_id) THEN
        INSERT INTO workflow_def (organization_id, code, name, version, status, created_at)
        VALUES (template_org_id, 'PURCHASE_ORDER', 'Purchase Order', 1, 'ACTIVE', CURRENT_TIMESTAMP)
        RETURNING id INTO po_wf_id;

        INSERT INTO workflow_step_def (organization_id, workflow_def_id, step_code, name, step_order, approver_type, approver_value, sla_hours)
        VALUES
            (template_org_id, po_wf_id, 'SUBMIT', 'Submit Purchase Order', 1, 'ROLE', 'EMPLOYEE', NULL),
            (template_org_id, po_wf_id, 'DEPARTMENT_APPROVAL', 'Department Head Approval', 2, 'ROLE', 'MANAGER', 24),
            (template_org_id, po_wf_id, 'PROCUREMENT_REVIEW', 'Procurement Review', 3, 'ROLE', 'PROCUREMENT', 48),
            (template_org_id, po_wf_id, 'FINANCE_APPROVAL', 'Finance Approval', 4, 'ROLE', 'FINANCE', 72),
            (template_org_id, po_wf_id, 'EXECUTIVE_APPROVAL', 'Executive Approval', 5, 'ROLE', 'EXECUTIVE', 96);
    END IF;

    -- ============================================
    -- 4. DISCOUNT APPROVAL TEMPLATE (موافقة على الخصم)
    -- ============================================
    IF NOT EXISTS (SELECT 1 FROM workflow_def WHERE code = 'DISCOUNT_APPROVAL' AND organization_id = template_org_id) THEN
        INSERT INTO workflow_def (organization_id, code, name, version, status, created_at)
        VALUES (template_org_id, 'DISCOUNT_APPROVAL', 'Discount Approval', 1, 'ACTIVE', CURRENT_TIMESTAMP)
        RETURNING id INTO discount_wf_id;

        INSERT INTO workflow_step_def (organization_id, workflow_def_id, step_code, name, step_order, approver_type, approver_value, sla_hours)
        VALUES
            (template_org_id, discount_wf_id, 'SUBMIT', 'Submit Discount Request', 1, 'ROLE', 'SALES', NULL),
            (template_org_id, discount_wf_id, 'SALES_MANAGER', 'Sales Manager Approval', 2, 'ROLE', 'SALES_MANAGER', 24),
            (template_org_id, discount_wf_id, 'FINANCE_REVIEW', 'Finance Review', 3, 'ROLE', 'FINANCE', 48),
            (template_org_id, discount_wf_id, 'GENERAL_MANAGER', 'General Manager Approval', 4, 'ROLE', 'GENERAL_MANAGER', 72);
    END IF;

    -- ============================================
    -- 5. HIRING REQUEST TEMPLATE (طلب توظيف)
    -- ============================================
    IF NOT EXISTS (SELECT 1 FROM workflow_def WHERE code = 'HIRING_REQUEST' AND organization_id = template_org_id) THEN
        INSERT INTO workflow_def (organization_id, code, name, version, status, created_at)
        VALUES (template_org_id, 'HIRING_REQUEST', 'Hiring Request', 1, 'ACTIVE', CURRENT_TIMESTAMP)
        RETURNING id INTO hiring_wf_id;

        INSERT INTO workflow_step_def (organization_id, workflow_def_id, step_code, name, step_order, approver_type, approver_value, sla_hours)
        VALUES
            (template_org_id, hiring_wf_id, 'SUBMIT', 'Submit Hiring Request', 1, 'ROLE', 'MANAGER', NULL),
            (template_org_id, hiring_wf_id, 'HR_REVIEW', 'HR Review', 2, 'ROLE', 'HR', 48),
            (template_org_id, hiring_wf_id, 'DEPARTMENT_APPROVAL', 'Department Head Approval', 3, 'ROLE', 'DEPARTMENT_HEAD', 72),
            (template_org_id, hiring_wf_id, 'BUDGET_APPROVAL', 'Budget Approval', 4, 'ROLE', 'FINANCE', 96),
            (template_org_id, hiring_wf_id, 'EXECUTIVE_APPROVAL', 'Executive Approval', 5, 'ROLE', 'EXECUTIVE', 120);
    END IF;

END $$;

-- Add comments
COMMENT ON TABLE workflow_def IS 'Workflow definitions including system templates';
COMMENT ON COLUMN workflow_def.code IS 'Unique workflow code within organization (e.g., LEAVE_REQUEST, EXPENSE_APPROVAL)';

