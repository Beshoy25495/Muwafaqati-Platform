package com.masaratx.report.repository;

import com.masaratx.infrastructure.softdelete.repository.SoftDeleteRepository;
import com.masaratx.report.entity.ReportDefinition;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportDefinitionRepository extends SoftDeleteRepository<ReportDefinition, Long> {
    
    Optional<ReportDefinition> findByCode(String code);
    
    List<ReportDefinition> findByOrganizationIdAndIsActive(Long organizationId, Boolean isActive);
    
    List<ReportDefinition> findByOrganizationIdAndCategory(Long organizationId, ReportDefinition.ReportCategory category);
    
    @Query("SELECT r FROM ReportDefinition r WHERE r.organizationId = :orgId AND r.isScheduled = true AND r.isActive = true")
    List<ReportDefinition> findScheduledReports(@Param("orgId") Long organizationId);
    
    boolean existsByCode(String code);
}

