package com.masaratx.infrastructure.idempotency.repository;

import com.masaratx.infrastructure.idempotency.entity.IdempotencyKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKey, Long> {
    
    Optional<IdempotencyKey> findByIdempotencyKey(String idempotencyKey);
    
    @Modifying
    @Query("DELETE FROM IdempotencyKey ik WHERE ik.expiresAt < :now")
    void deleteExpiredKeys(@Param("now") LocalDateTime now);
    
    @Query("SELECT ik FROM IdempotencyKey ik WHERE ik.idempotencyKey = :key AND ik.organizationId = :orgId")
    Optional<IdempotencyKey> findByKeyAndOrganization(@Param("key") String key, @Param("orgId") Long organizationId);
}

