package com.masaratx.workflow.repository;

import com.masaratx.infrastructure.tenant.entity.Organization;
import com.masaratx.workflow.entity.WorkflowDef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowDefRepository extends JpaRepository<WorkflowDef, Long> {
    List<WorkflowDef> findByOrganizationAndStatus(Organization organization, WorkflowDef.WorkflowStatus status);
    
    Optional<WorkflowDef> findByOrganizationAndCode(Organization organization, String code);
    
    @Query("SELECT w FROM WorkflowDef w WHERE w.organization = :org AND w.code = :code AND w.status = 'ACTIVE'")
    Optional<WorkflowDef> findActiveByOrganizationAndCode(@Param("org") Organization organization, @Param("code") String code);
    
    boolean existsByOrganizationAndCode(Organization organization, String code);
}

