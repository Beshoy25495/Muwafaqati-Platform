# Soft Delete Implementation

## Overview

Soft delete functionality allows important data to be marked as deleted without actually removing it from the database. This maintains data integrity, audit trails, and enables data recovery.

## Architecture

### Base Entity: `SoftDeletable`

All entities that need soft delete functionality extend `SoftDeletable`:

```java
@Entity
@Table(name = "users")
@SQLDelete(sql = "UPDATE users SET deleted_at = CURRENT_TIMESTAMP, deleted = true WHERE id = ?")
public class User extends SoftDeletable {
    // entity fields
}
```

### Features

- **Automatic Filtering**: Soft-deleted entities are automatically excluded from queries using `@Where` clause
- **Audit Trail**: Tracks who deleted and when (`deleted_by`, `deleted_at`)
- **Recovery**: Deleted entities can be restored
- **Hard Delete**: Option to permanently delete old soft-deleted records

## Database Schema

Each table with soft delete has three columns:

```sql
deleted BOOLEAN NOT NULL DEFAULT FALSE,
deleted_at TIMESTAMP,
deleted_by BIGINT
```

## Repository Interface

Extend `SoftDeleteRepository` instead of `JpaRepository`:

```java
public interface UserRepository extends SoftDeleteRepository<User, Long> {
    // custom queries
}
```

### Available Methods

- `findById(id)` - Returns only non-deleted entities
- `findByIdIncludingDeleted(id)` - Returns entity even if deleted
- `findAllIncludingDeleted()` - Returns all entities including deleted
- `findAllDeleted()` - Returns only deleted entities
- `restoreById(id)` - Restores a soft-deleted entity
- `hardDeleteBefore(date)` - Permanently deletes old soft-deleted records
- `countDeleted()` - Counts soft-deleted entities

## Service Usage

### Soft Delete

```java
@Transactional
public void deleteUser(Long id, Long companyId, Long deletedBy) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException("User not found"));
    
    user.softDelete(deletedBy);
    userRepository.save(user);
}
```

### Restore

```java
@Transactional
public void restoreUser(Long id, Long companyId) {
    User user = userRepository.findByIdIncludingDeleted(id)
            .orElseThrow(() -> new BusinessException("User not found"));
    
    user.restore();
    userRepository.save(user);
}
```

### Query Deleted Records

```java
@Transactional(readOnly = true)
public List<UserResponse> getDeletedUsers(Long companyId) {
    return userRepository.findAllDeleted().stream()
            .filter(user -> user.getCompanyId().equals(companyId))
            .map(userMapper::toResponse)
            .collect(Collectors.toList());
}
```

## API Endpoints

### Delete (Soft Delete)

```http
DELETE /api/users/{id}
X-Company-Id: 1
X-User-Id: 123
```

### Restore

```http
PUT /api/users/{id}/restore
X-Company-Id: 1
```

### List Deleted

```http
GET /api/users/deleted
X-Company-Id: 1
```

## Best Practices

1. **Always use soft delete for important data** (users, companies, transactions)
2. **Track who deleted** - Pass `deletedBy` from authentication context
3. **Regular cleanup** - Schedule hard delete for records deleted > 1 year ago
4. **Unique constraints** - Consider adding `deleted` to unique constraints:
   ```sql
   UNIQUE (email, company_id, deleted)
   ```
5. **Index deleted column** - For performance on soft delete queries

## Migration

Run the Flyway migration to add soft delete columns:

```sql
-- V2__Add_soft_delete_columns.sql
ALTER TABLE users 
ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE,
ADD COLUMN deleted_at TIMESTAMP,
ADD COLUMN deleted_by BIGINT;
```

## Cleanup Job

Schedule a job to permanently delete old soft-deleted records:

```java
@Scheduled(cron = "0 0 2 * * ?") // Daily at 2 AM
public void cleanupOldDeletedRecords() {
    LocalDateTime oneYearAgo = LocalDateTime.now().minusYears(1);
    userRepository.hardDeleteBefore(oneYearAgo);
    companyRepository.hardDeleteBefore(oneYearAgo);
}
```

