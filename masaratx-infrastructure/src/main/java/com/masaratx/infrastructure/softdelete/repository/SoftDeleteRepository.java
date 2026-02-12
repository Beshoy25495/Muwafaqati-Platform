package com.masaratx.infrastructure.softdelete.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Base repository interface for entities with soft delete functionality.
 * 
 * Usage:
 * <pre>
 * {@code
 * public interface UserRepository extends SoftDeleteRepository<User, Long> {
 *     // custom queries
 * }
 * }
 * </pre>
 */
@NoRepositoryBean
public interface SoftDeleteRepository<T, ID> extends JpaRepository<T, ID> {

    /**
     * Find entity by ID including soft-deleted ones.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.id = :id")
    Optional<T> findByIdIncludingDeleted(ID id);

    /**
     * Find all entities including soft-deleted ones.
     */
    @Query("SELECT e FROM #{#entityName} e")
    List<T> findAllIncludingDeleted();

    /**
     * Find only soft-deleted entities.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.deleted = true")
    List<T> findAllDeleted();

    /**
     * Restore a soft-deleted entity.
     */
    @Modifying
    @Query("UPDATE #{#entityName} e SET e.deleted = false, e.deletedAt = null, e.deletedBy = null WHERE e.id = :id")
    void restoreById(ID id);

    /**
     * Hard delete entities that were soft-deleted before the specified date.
     * Use with caution - this permanently removes data.
     */
    @Modifying
    @Query("DELETE FROM #{#entityName} e WHERE e.deleted = true AND e.deletedAt < :beforeDate")
    void hardDeleteBefore(LocalDateTime beforeDate);

    /**
     * Count soft-deleted entities.
     */
    @Query("SELECT COUNT(e) FROM #{#entityName} e WHERE e.deleted = true")
    long countDeleted();
}

