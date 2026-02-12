package com.masaratx.infrastructure.softdelete.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;

/**
 * Base entity class for soft delete functionality.
 * Entities extending this class will have automatic soft delete support.
 * 
 * Usage:
 * <pre>
 * {@code
 * @Entity
 * @Table(name = "users")
 * @SuperBuilder
 * public class User extends SoftDeletable {
 *     // entity fields
 * }
 * }
 * </pre>
 */
@MappedSuperclass
@Getter
@Setter
@SuperBuilder
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
@Where(clause = "deleted = false OR deleted IS NULL")
public abstract class SoftDeletable {

    @Column(name = "deleted", nullable = false)
    @org.hibernate.annotations.ColumnDefault("false")
    private Boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by")
    private Long deletedBy;

    /**
     * Soft delete the entity.
     * @param deletedBy ID of the user performing the deletion
     */
    public void softDelete(Long deletedBy) {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedBy = deletedBy;
    }

    /**
     * Restore a soft-deleted entity.
     */
    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
    }

    /**
     * Check if the entity is soft deleted.
     */
    public boolean isDeleted() {
        return Boolean.TRUE.equals(deleted);
    }
}

