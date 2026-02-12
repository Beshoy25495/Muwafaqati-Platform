package com.masaratx.report.repository;

import com.masaratx.report.entity.ReportDefinition;
import com.masaratx.report.entity.ReportExecution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReportExecutionRepository extends JpaRepository<ReportExecution, Long> {
    
    List<ReportExecution> findByReportDefinition(ReportDefinition reportDefinition);
    
    List<ReportExecution> findByOrganizationIdOrderByExecutedAtDesc(Long organizationId);
    
    Page<ReportExecution> findByOrganizationIdOrderByExecutedAtDesc(Long organizationId, Pageable pageable);
    
    List<ReportExecution> findByExecutedByOrderByExecutedAtDesc(Long executedBy);
    
    @Query("SELECT re FROM ReportExecution re WHERE re.organizationId = :orgId AND re.executedAt >= :fromDate AND re.executedAt <= :toDate ORDER BY re.executedAt DESC")
    List<ReportExecution> findByOrganizationIdAndDateRange(
            @Param("orgId") Long organizationId,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate);
    
    @Query("SELECT COUNT(re) FROM ReportExecution re WHERE re.reportDefinition = :reportDef AND re.status = 'COMPLETED'")
    long countSuccessfulExecutions(@Param("reportDef") ReportDefinition reportDefinition);
}

