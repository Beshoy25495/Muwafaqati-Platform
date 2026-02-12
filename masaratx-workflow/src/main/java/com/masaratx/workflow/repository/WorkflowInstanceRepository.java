package com.masaratx.workflow.repository;

import com.masaratx.infrastructure.tenant.entity.Organization;
import com.masaratx.workflow.entity.WorkflowDef;
import com.masaratx.workflow.entity.WorkflowInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, Long> {
    List<WorkflowInstance> findByOrganizationAndStatus(Organization organization, WorkflowInstance.InstanceStatus status);
    
    List<WorkflowInstance> findByOrganizationAndWorkflowDef(Organization organization, WorkflowDef workflowDef);
    
    @Query("SELECT wi FROM WorkflowInstance wi WHERE wi.organization = :org AND wi.status = :status ORDER BY wi.startedAt DESC")
    List<WorkflowInstance> findByOrganizationAndStatusOrderByStartedAtDesc(
        @Param("org") Organization organization, 
        @Param("status") WorkflowInstance.InstanceStatus status
    );
}

