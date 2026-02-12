# Flyway Migration Guide

## Overview

Flyway is configured in all modules that require database access:
- `masaratx-user-management`
- `masaratx-workflow`
- `masaratx-audit`
- `masaratx-central-config`

## Migration File Naming Convention

Flyway migrations follow this naming pattern:
```
V{version}__{description}.sql
```

Examples:
- `V1__Create_companies_and_users.sql`
- `V2__Add_indexes.sql`
- `V3__Update_workflow_table.sql`

## Migration Locations

### User Management Module
```
masaratx-user-management/src/main/resources/db/migration/
```

### Workflow Module
```
masaratx-workflow/src/main/resources/db/migration/
```

### Audit Module
```
masaratx-audit/src/main/resources/db/migration/
```

### Central Config Module
```
masaratx-central-config/src/main/resources/db/migration/
```

## Configuration

Flyway is configured in `application.yml` for each module:

```yaml
spring:
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
    validate-on-migrate: true
```

## Creating New Migrations

### Step 1: Create Migration File

Create a new SQL file following the naming convention:
```
V{next_version}__{description}.sql
```

### Step 2: Write SQL

Example migration:
```sql
-- Flyway Migration: Add new column to users table
-- Version: 2

ALTER TABLE users ADD COLUMN phone_number VARCHAR(20);

CREATE INDEX idx_user_phone ON users(phone_number);

COMMENT ON COLUMN users.phone_number IS 'User phone number';
```

### Step 3: Test Migration

1. Start the application
2. Flyway will automatically run migrations on startup
3. Check logs for migration status

## Best Practices

1. **Always use transactions**: Wrap DDL statements in transactions when possible
2. **Idempotent migrations**: Use `IF NOT EXISTS` and `IF EXISTS` clauses
3. **Version numbers**: Always increment version numbers sequentially
4. **Descriptive names**: Use clear, descriptive names for migration files
5. **Test locally**: Always test migrations in a local environment first
6. **Backup before migration**: Always backup production database before running migrations

## Rollback Strategy

Flyway doesn't support automatic rollbacks. For rollbacks:

1. Create a new migration that reverses the changes
2. Or manually restore from backup

Example rollback migration:
```sql
-- Flyway Migration: Rollback phone_number column
-- Version: 3

ALTER TABLE users DROP COLUMN IF EXISTS phone_number;
```

## Migration Status

Check migration status in application logs:
```
Flyway Community Edition 9.x.x by Red Hat
Database: jdbc:postgresql://localhost:5432/masaratx_db
Successfully validated 3 migrations (execution time 00:00.012s)
Current version of schema "public": 3
Schema "public" is up to date. No migration necessary.
```

## Common Commands

### Check Migration Status (via logs)
Monitor application startup logs for Flyway output.

### Manual Migration (if needed)
```bash
# Using Flyway CLI (if installed)
flyway migrate -url=jdbc:postgresql://localhost:5432/masaratx_db \
  -user=masaratx_user -password=masaratx_pass \
  -locations=filesystem:src/main/resources/db/migration
```

## Troubleshooting

### Migration Fails

1. Check error message in logs
2. Fix SQL syntax errors
3. Ensure database user has proper permissions
4. Verify table doesn't already exist (if using CREATE TABLE)

### Migration Already Applied

If a migration was partially applied:
1. Check `flyway_schema_history` table
2. Manually fix the database state
3. Mark migration as applied: `INSERT INTO flyway_schema_history ...`

### Reset Database (Development Only)

⚠️ **WARNING**: Only use in development!

```sql
-- Drop all tables
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;

-- Or use Flyway clean (via application)
```

## Schema History Table

Flyway creates a `flyway_schema_history` table to track migrations:
```sql
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```

This table shows:
- Migration version
- Description
- Type (SQL, JAVA, etc.)
- Checksum
- Installed timestamp
- Success status

## Multi-Module Considerations

Each module has its own Flyway configuration and migration path:
- **User Management**: Manages `companies` and `users` tables
- **Workflow**: Manages `workflows`, `workflow_steps`, `requests`, `approvals` tables
- **Audit**: Manages `audit_logs` table
- **Central Config**: Manages `config_properties` table

**Important**: Ensure migrations don't conflict between modules. Each module should only manage its own tables.

## Integration with Debezium CDC

When creating migrations:
1. New tables are automatically captured by Debezium
2. Schema changes are tracked in Kafka schema registry
3. Ensure CDC connector is restarted after major schema changes

## Example Migration Workflow

1. **Development**:
   ```sql
   -- V4__Add_notifications_table.sql
   CREATE TABLE notifications (
       id BIGSERIAL PRIMARY KEY,
       ...
   );
   ```

2. **Test locally**: Run application, verify migration

3. **Commit**: Add migration file to version control

4. **Deploy**: Migration runs automatically on application startup

5. **Verify**: Check logs and database state

