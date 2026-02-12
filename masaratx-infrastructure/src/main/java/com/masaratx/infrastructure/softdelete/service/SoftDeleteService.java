package com.masaratx.infrastructure.softdelete.service;

import com.masaratx.infrastructure.softdelete.entity.SoftDeletable;
import com.masaratx.infrastructure.softdelete.repository.SoftDeleteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing soft delete operations.
 * Provides utilities for soft deleting, restoring, and cleaning up entities.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SoftDeleteService {

    /**
     * Soft delete an entity by ID.
     */
    @Transactional
    public <T extends SoftDeletable, ID> void softDelete(
            SoftDeleteRepository<T, ID> repository, ID id, Long deletedBy) {
        Optional<T> entity = repository.findById(id);

        if (entity.isPresent()) {

            T e = entity.get();
            e.softDelete(deletedBy);
            repository.save(e);

            log.info("Soft deleted entity {} with ID: {}", e.getClass().getSimpleName(), id);
        } else {
            log.warn("Entity with ID {} not found for soft delete", id);
        }
    }

    /**
     * Restore a soft-deleted entity.
     */
    @Transactional
    public <T extends SoftDeletable, ID> void restore(SoftDeleteRepository<T, ID> repository, ID id) {
        Optional<T> entity = repository.findByIdIncludingDeleted(id);

        if (entity.isPresent()) {

            T e = entity.get();
            if (e.isDeleted()) {

                e.restore();
                repository.save(e);

                log.info("Restored entity {} with ID: {}", e.getClass().getSimpleName(), id);
            } else {
                log.warn("Entity with ID {} is not deleted", id);
            }
        } else {
            log.warn("Entity with ID {} not found for restore", id);
        }
    }

    /**
     * Hard delete entities that were soft-deleted before the specified date.
     * WARNING: This permanently removes data from the database.
     */
    @Transactional
    public <T extends SoftDeletable, ID> void hardDeleteBefore(
            SoftDeleteRepository<T, ID> repository, LocalDateTime beforeDate) {

        long count = repository.countDeleted();

        repository.hardDeleteBefore(beforeDate);

        log.info("Hard deleted {} entities deleted before {}", count, beforeDate);
    }

    /**
     * Get all soft-deleted entities.
     */
    @Transactional(readOnly = true)
    public <T extends SoftDeletable, ID> List<T> findAllDeleted(SoftDeleteRepository<T, ID> repository) {
        return repository.findAllDeleted();
    }
}

