package com.masaratx.audit.repository;

import com.masaratx.audit.entity.AuditLog;
import com.masaratx.audit.entity.AuditLog.ActionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for AuditLog entity
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long>, JpaSpecificationExecutor<AuditLog> {
    
    Page<AuditLog> findByBranchId(Long branchId, Pageable pageable);
    
    Page<AuditLog> findByUserId(Long userId, Pageable pageable);
    
    Page<AuditLog> findByActionType(ActionType actionType, Pageable pageable);
    
    Page<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId, Pageable pageable);
    
    Page<AuditLog> findByCorrelationId(String correlationId, Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.createdAt BETWEEN :startDate AND :endDate")
    Page<AuditLog> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                   @Param("endDate") LocalDateTime endDate, 
                                   Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.responseStatus >= 400")
    Page<AuditLog> findErrors(Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.errorMessage IS NOT NULL")
    Page<AuditLog> findWithErrors(Pageable pageable);
    
    List<AuditLog> findBySessionId(String sessionId);
}

