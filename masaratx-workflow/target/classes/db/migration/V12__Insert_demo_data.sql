-- Flyway Migration: Insert comprehensive demo data
-- Version: 12
-- Description: Creates complete demo data for Portal -> Organization -> Branch -> User -> Role -> Privilege hierarchy
--              and workflow system data

-- ============================================
-- 1. PRIVILEGES (System-wide permissions)
-- ============================================
INSERT INTO privileges (code, name, description, resource, action, created_at) VALUES
-- User Management Privileges
('USER_CREATE', 'Create User', 'Permission to create new users', 'USER', 'CREATE', CURRENT_TIMESTAMP),
('USER_READ', 'Read User', 'Permission to view user information', 'USER', 'READ', CURRENT_TIMESTAMP),
('USER_UPDATE', 'Update User', 'Permission to update user information', 'USER', 'UPDATE', CURRENT_TIMESTAMP),
('USER_DELETE', 'Delete User', 'Permission to delete users', 'USER', 'DELETE', CURRENT_TIMESTAMP),
('USER_ACTIVATE', 'Activate User', 'Permission to activate/deactivate users', 'USER', 'UPDATE', CURRENT_TIMESTAMP),

-- Organization Management Privileges
('ORG_CREATE', 'Create Organization', 'Permission to create new organizations', 'ORGANIZATION', 'CREATE', CURRENT_TIMESTAMP),
('ORG_READ', 'Read Organization', 'Permission to view organization information', 'ORGANIZATION', 'READ', CURRENT_TIMESTAMP),
('ORG_UPDATE', 'Update Organization', 'Permission to update organization information', 'ORGANIZATION', 'UPDATE', CURRENT_TIMESTAMP),
('ORG_DELETE', 'Delete Organization', 'Permission to delete organizations', 'ORGANIZATION', 'DELETE', CURRENT_TIMESTAMP),

-- Branch Management Privileges
('BRANCH_CREATE', 'Create Branch', 'Permission to create new branches', 'BRANCH', 'CREATE', CURRENT_TIMESTAMP),
('BRANCH_READ', 'Read Branch', 'Permission to view branch information', 'BRANCH', 'READ', CURRENT_TIMESTAMP),
('BRANCH_UPDATE', 'Update Branch', 'Permission to update branch information', 'BRANCH', 'UPDATE', CURRENT_TIMESTAMP),
('BRANCH_DELETE', 'Delete Branch', 'Permission to delete branches', 'BRANCH', 'DELETE', CURRENT_TIMESTAMP),

-- Workflow Privileges
('WORKFLOW_CREATE', 'Create Workflow', 'Permission to create workflow definitions', 'WORKFLOW', 'CREATE', CURRENT_TIMESTAMP),
('WORKFLOW_READ', 'Read Workflow', 'Permission to view workflow definitions', 'WORKFLOW', 'READ', CURRENT_TIMESTAMP),
('WORKFLOW_UPDATE', 'Update Workflow', 'Permission to update workflow definitions', 'WORKFLOW', 'UPDATE', CURRENT_TIMESTAMP),
('WORKFLOW_DELETE', 'Delete Workflow', 'Permission to delete workflow definitions', 'WORKFLOW', 'DELETE', CURRENT_TIMESTAMP),
('WORKFLOW_APPROVE', 'Approve Workflow', 'Permission to approve workflow requests', 'WORKFLOW', 'APPROVE', CURRENT_TIMESTAMP),
('WORKFLOW_REJECT', 'Reject Workflow', 'Permission to reject workflow requests', 'WORKFLOW', 'REJECT', CURRENT_TIMESTAMP),
('WORKFLOW_SUBMIT', 'Submit Workflow', 'Permission to submit workflow requests', 'WORKFLOW', 'CREATE', CURRENT_TIMESTAMP),

-- Report Privileges
('REPORT_CREATE', 'Create Report', 'Permission to create reports', 'REPORT', 'CREATE', CURRENT_TIMESTAMP),
('REPORT_READ', 'Read Report', 'Permission to view reports', 'REPORT', 'READ', CURRENT_TIMESTAMP),
('REPORT_EXPORT', 'Export Report', 'Permission to export reports', 'REPORT', 'READ', CURRENT_TIMESTAMP),

-- File Management Privileges
('FILE_UPLOAD', 'Upload File', 'Permission to upload files', 'FILE', 'CREATE', CURRENT_TIMESTAMP),
('FILE_DOWNLOAD', 'Download File', 'Permission to download files', 'FILE', 'READ', CURRENT_TIMESTAMP),
('FILE_DELETE', 'Delete File', 'Permission to delete files', 'FILE', 'DELETE', CURRENT_TIMESTAMP),

-- Audit Privileges
('AUDIT_READ', 'Read Audit Logs', 'Permission to view audit logs', 'AUDIT', 'READ', CURRENT_TIMESTAMP),
('AUDIT_EXPORT', 'Export Audit Logs', 'Permission to export audit logs', 'AUDIT', 'READ', CURRENT_TIMESTAMP)
ON CONFLICT (code) DO NOTHING;

-- ============================================
-- 2. PORTAL
-- ============================================
INSERT INTO portals (id, name, domain, subscription_tier, is_active, max_users, subscription_start, subscription_end, created_at)
VALUES (1, 'Demo Portal', 'demo.masaratx.com', 'ENTERPRISE', true, 1000, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP + INTERVAL '1 year', CURRENT_TIMESTAMP)
ON CONFLICT (domain) DO NOTHING;

-- ============================================
-- 3. ORGANIZATION
-- ============================================
INSERT INTO organizations (id, portal_id, code, name, status, subscription_plan, subscription_end, created_at)
VALUES (1, 1, 'DEMO_ORG', 'Demo Organization', 'ACTIVE', 'ENTERPRISE', CURRENT_TIMESTAMP + INTERVAL '1 year', CURRENT_TIMESTAMP)
ON CONFLICT (portal_id, code) DO NOTHING;

-- ============================================
-- 4. BRANCHES
-- ============================================
INSERT INTO branches (id, organization_id, code, name, description, is_active, created_at) VALUES
(1, 1, 'HR', 'Human Resources', 'HR department for employee management', true, CURRENT_TIMESTAMP),
(2, 1, 'IT', 'Information Technology', 'IT department for technical support', true, CURRENT_TIMESTAMP),
(3, 1, 'FINANCE', 'Finance', 'Finance department for financial operations', true, CURRENT_TIMESTAMP),
(4, 1, 'OPERATIONS', 'Operations', 'Operations department for business operations', true, CURRENT_TIMESTAMP)
ON CONFLICT (organization_id, code) DO NOTHING;

-- ============================================
-- 5. ROLES (Organization-specific)
-- ============================================
INSERT INTO roles (id, organization_id, code, name, description, is_active, created_at) VALUES
(1, 1, 'SUPER_ADMIN', 'Super Administrator', 'Full system access with all privileges', true, CURRENT_TIMESTAMP),
(2, 1, 'ADMIN', 'Administrator', 'Administrative access with most privileges', true, CURRENT_TIMESTAMP),
(3, 1, 'MANAGER', 'Manager', 'Management access with approval and read privileges', true, CURRENT_TIMESTAMP),
(4, 1, 'APPROVER', 'Approver', 'Can approve/reject workflow requests', true, CURRENT_TIMESTAMP),
(5, 1, 'EMPLOYEE', 'Employee', 'Basic employee access with limited privileges', true, CURRENT_TIMESTAMP),
(6, 1, 'HR_MANAGER', 'HR Manager', 'HR-specific management role', true, CURRENT_TIMESTAMP),
(7, 1, 'IT_ADMIN', 'IT Administrator', 'IT-specific administrative role', true, CURRENT_TIMESTAMP)
ON CONFLICT (organization_id, code) DO NOTHING;

-- ============================================
-- 6. ROLE-PRIVILEGE ASSIGNMENTS
-- ============================================
-- Super Admin: All privileges
INSERT INTO role_privileges (role_id, privilege_id)
SELECT 1, id FROM privileges
ON CONFLICT DO NOTHING;

-- Admin: All except super admin specific
INSERT INTO role_privileges (role_id, privilege_id)
SELECT 2, id FROM privileges
WHERE code NOT LIKE 'AUDIT_EXPORT'
ON CONFLICT DO NOTHING;

-- Manager: Read, Update, Approve privileges
INSERT INTO role_privileges (role_id, privilege_id)
SELECT 3, id FROM privileges
WHERE action IN ('READ', 'UPDATE', 'APPROVE') OR code IN ('WORKFLOW_SUBMIT', 'REPORT_READ', 'REPORT_EXPORT', 'FILE_UPLOAD', 'FILE_DOWNLOAD')
ON CONFLICT DO NOTHING;

-- Approver: Approve/Reject workflows, Read access
INSERT INTO role_privileges (role_id, privilege_id)
SELECT 4, id FROM privileges
WHERE code IN ('WORKFLOW_READ', 'WORKFLOW_APPROVE', 'WORKFLOW_REJECT', 'USER_READ', 'REPORT_READ', 'FILE_DOWNLOAD')
ON CONFLICT DO NOTHING;

-- Employee: Basic read and submit
INSERT INTO role_privileges (role_id, privilege_id)
SELECT 5, id FROM privileges
WHERE code IN ('WORKFLOW_READ', 'WORKFLOW_SUBMIT', 'USER_READ', 'REPORT_READ', 'FILE_UPLOAD', 'FILE_DOWNLOAD')
ON CONFLICT DO NOTHING;

-- HR Manager: HR-specific + Manager privileges
INSERT INTO role_privileges (role_id, privilege_id)
SELECT 6, id FROM privileges
WHERE resource IN ('USER', 'ORGANIZATION', 'BRANCH') OR code IN ('WORKFLOW_READ', 'WORKFLOW_APPROVE', 'REPORT_READ', 'REPORT_EXPORT')
ON CONFLICT DO NOTHING;

-- IT Admin: IT-specific + Admin privileges (except user management)
INSERT INTO role_privileges (role_id, privilege_id)
SELECT 7, id FROM privileges
WHERE resource IN ('WORKFLOW', 'REPORT', 'FILE', 'AUDIT') OR code IN ('ORG_READ', 'BRANCH_READ')
ON CONFLICT DO NOTHING;

-- ============================================
-- 7. USERS
-- ============================================
-- Password hash for "password123" using BCrypt (you should use proper password hashing in production)
-- This is a demo hash - in production, use BCryptPasswordEncoder
INSERT INTO users (id, portal_id, organization_id, branch_id, username, email, password_hash, first_name, last_name, is_active, created_at) VALUES
-- Super Admin
(1, 1, 1, 2, 'superadmin', 'superadmin@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Super', 'Admin', true, CURRENT_TIMESTAMP),

-- Admins
(2, 1, 1, 2, 'admin', 'admin@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System', 'Administrator', true, CURRENT_TIMESTAMP),
(3, 1, 1, 2, 'itadmin', 'itadmin@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'IT', 'Administrator', true, CURRENT_TIMESTAMP),

-- Managers
(4, 1, 1, 1, 'hrmanager', 'hrmanager@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'HR', 'Manager', true, CURRENT_TIMESTAMP),
(5, 1, 1, 3, 'financemanager', 'financemanager@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Finance', 'Manager', true, CURRENT_TIMESTAMP),
(6, 1, 1, 4, 'opsmanager', 'opsmanager@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Operations', 'Manager', true, CURRENT_TIMESTAMP),

-- Approvers
(7, 1, 1, 1, 'approver1', 'approver1@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John', 'Approver', true, CURRENT_TIMESTAMP),
(8, 1, 1, 2, 'approver2', 'approver2@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Jane', 'Approver', true, CURRENT_TIMESTAMP),

-- Employees
(9, 1, 1, 1, 'employee1', 'employee1@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Alice', 'Employee', true, CURRENT_TIMESTAMP),
(10, 1, 1, 2, 'employee2', 'employee2@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Bob', 'Employee', true, CURRENT_TIMESTAMP),
(11, 1, 1, 3, 'employee3', 'employee3@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Charlie', 'Employee', true, CURRENT_TIMESTAMP),
(12, 1, 1, 4, 'employee4', 'employee4@demo.masaratx.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Diana', 'Employee', true, CURRENT_TIMESTAMP)
ON CONFLICT (organization_id, email) DO NOTHING;

-- ============================================
-- 7a. USER-ROLE ASSIGNMENTS (Many-to-Many)
-- ============================================
-- Users can have multiple roles - assign roles to users
INSERT INTO user_roles (user_id, role_id) VALUES
-- Super Admin has Super Admin role
(1, 1),

-- Admins
(2, 2), -- System Admin has Admin role
(3, 7), -- IT Admin has IT Admin role
(3, 2), -- IT Admin also has Admin role (multiple roles example)

-- Managers
(4, 6), -- HR Manager has HR Manager role
(4, 3), -- HR Manager also has Manager role
(5, 3), -- Finance Manager has Manager role
(6, 3), -- Operations Manager has Manager role

-- Approvers
(7, 4), -- Approver 1 has Approver role
(7, 5), -- Approver 1 also has Employee role (can submit and approve)
(8, 4), -- Approver 2 has Approver role
(8, 5), -- Approver 2 also has Employee role

-- Employees
(9, 5), -- Employee 1 has Employee role
(10, 5), -- Employee 2 has Employee role
(11, 5), -- Employee 3 has Employee role
(12, 5) -- Employee 4 has Employee role
ON CONFLICT DO NOTHING;

-- ============================================
-- 8. WORKFLOW DEFINITIONS (if organization table exists in workflow schema)
-- ============================================
-- Note: This assumes the organization table exists in the workflow service schema
-- If not, you may need to reference the organizations table from user-management schema

-- Insert organization if it doesn't exist in workflow schema
INSERT INTO organization (id, code, name, status, subscription_plan, subscription_end, created_at)
VALUES (1, 'DEMO_ORG', 'Demo Organization', 'ACTIVE', 'ENTERPRISE', CURRENT_TIMESTAMP + INTERVAL '1 year', CURRENT_TIMESTAMP)
ON CONFLICT (code) DO NOTHING;

-- Workflow Definitions
INSERT INTO workflow_def (id, organization_id, code, name, version, status, created_at) VALUES
(1, 1, 'LEAVE_REQUEST', 'Leave Request Workflow', 1, 'ACTIVE', CURRENT_TIMESTAMP),
(2, 1, 'EXPENSE_APPROVAL', 'Expense Approval Workflow', 1, 'ACTIVE', CURRENT_TIMESTAMP),
(3, 1, 'PURCHASE_REQUEST', 'Purchase Request Workflow', 1, 'ACTIVE', CURRENT_TIMESTAMP),
(4, 1, 'ONBOARDING', 'Employee Onboarding Workflow', 1, 'ACTIVE', CURRENT_TIMESTAMP)
ON CONFLICT (organization_id, code) DO NOTHING;

-- Workflow Step Definitions for Leave Request
INSERT INTO workflow_step_def (id, organization_id, workflow_def_id, step_code, name, step_order, approver_type, approver_value, sla_hours, created_at) VALUES
(1, 1, 1, 'SUBMIT', 'Submit Leave Request', 1, 'ROLE', 'EMPLOYEE', NULL, CURRENT_TIMESTAMP),
(2, 1, 1, 'MANAGER_APPROVAL', 'Manager Approval', 2, 'ROLE', 'MANAGER', 24, CURRENT_TIMESTAMP),
(3, 1, 1, 'HR_APPROVAL', 'HR Approval', 3, 'ROLE', 'HR_MANAGER', 48, CURRENT_TIMESTAMP),
(4, 1, 1, 'FINAL_APPROVAL', 'Final Approval', 4, 'ROLE', 'ADMIN', 72, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- Workflow Step Definitions for Expense Approval
INSERT INTO workflow_step_def (id, organization_id, workflow_def_id, step_code, name, step_order, approver_type, approver_value, sla_hours, created_at) VALUES
(5, 1, 2, 'SUBMIT', 'Submit Expense', 1, 'ROLE', 'EMPLOYEE', NULL, CURRENT_TIMESTAMP),
(6, 1, 2, 'MANAGER_APPROVAL', 'Manager Approval', 2, 'ROLE', 'MANAGER', 24, CURRENT_TIMESTAMP),
(7, 1, 2, 'FINANCE_APPROVAL', 'Finance Approval', 3, 'ROLE', 'MANAGER', 48, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- ============================================
-- 9. WORKFLOW INSTANCES (Sample workflow requests)
-- ============================================
INSERT INTO workflow_instance (id, organization_id, workflow_def_id, status, data, started_at) VALUES
(1, 1, 1, 'IN_PROGRESS', '{"leaveType": "Annual", "startDate": "2025-01-15", "endDate": "2025-01-20", "days": 5, "reason": "Family vacation"}', CURRENT_TIMESTAMP),
(2, 1, 2, 'IN_PROGRESS', '{"expenseType": "Travel", "amount": 500, "currency": "USD", "description": "Business trip expenses"}', CURRENT_TIMESTAMP),
(3, 1, 1, 'APPROVED', '{"leaveType": "Sick", "startDate": "2025-01-10", "endDate": "2025-01-12", "days": 2, "reason": "Medical appointment"}', CURRENT_TIMESTAMP - INTERVAL '2 days')
ON CONFLICT DO NOTHING;

-- Step Instances
INSERT INTO step_instance (id, organization_id, workflow_instance_id, step_def_id, status, assigned_to, started_at, completed_at) VALUES
(1, 1, 1, 1, 'COMPLETED', 9, CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP - INTERVAL '1 day'),
(2, 1, 1, 2, 'IN_PROGRESS', 5, CURRENT_TIMESTAMP - INTERVAL '12 hours', NULL),
(3, 1, 2, 5, 'COMPLETED', 10, CURRENT_TIMESTAMP - INTERVAL '2 hours', CURRENT_TIMESTAMP - INTERVAL '2 hours'),
(4, 1, 2, 6, 'PENDING', NULL, NULL, NULL),
(5, 1, 3, 1, 'COMPLETED', 11, CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP - INTERVAL '3 days'),
(6, 1, 3, 2, 'COMPLETED', 5, CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '2 days'),
(7, 1, 3, 3, 'COMPLETED', 4, CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP - INTERVAL '1 day'),
(8, 1, 3, 4, 'COMPLETED', 2, CURRENT_TIMESTAMP - INTERVAL '12 hours', CURRENT_TIMESTAMP - INTERVAL '12 hours')
ON CONFLICT DO NOTHING;

-- ============================================
-- 10. COMMENTS
-- ============================================
COMMENT ON TABLE role_privileges IS 'Junction table linking roles to their assigned privileges';
COMMENT ON TABLE user_roles IS 'Junction table linking users to their assigned roles - users can have multiple roles';

-- ============================================
-- DEMO DATA SUMMARY
-- ============================================
-- Portal: 1 (Demo Portal)
-- Organization: 1 (Demo Organization)
-- Branches: 4 (HR, IT, Finance, Operations)
-- Privileges: 25+ system-wide privileges
-- Roles: 7 (Super Admin, Admin, Manager, Approver, Employee, HR Manager, IT Admin)
-- Users: 12 (with one or more roles assigned via user_roles junction table)
-- User-Role Assignments: Multiple users have multiple roles (e.g., IT Admin has both IT Admin and Admin roles)
-- Workflow Definitions: 4 (Leave Request, Expense Approval, Purchase Request, Onboarding)
-- Workflow Instances: 3 (sample workflow requests)
-- Step Instances: 8 (workflow step executions)
--
-- Note: Users can have multiple roles. The union of all privileges from all assigned roles
-- determines what actions a user can perform. For example:
-- - IT Admin (user 3) has both IT Admin role and Admin role
-- - HR Manager (user 4) has both HR Manager role and Manager role
-- - Approvers (users 7, 8) have both Approver role and Employee role
