package com.masaratx.workflow.repository;

import com.masaratx.workflow.entity.StepInstance;
import com.masaratx.workflow.entity.WorkflowInstance;
import com.masaratx.workflow.entity.WorkflowStepDef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StepInstanceRepository extends JpaRepository<StepInstance, Long> {
    List<StepInstance> findByWorkflowInstance(WorkflowInstance workflowInstance);
    
    List<StepInstance> findByWorkflowInstanceAndStatus(WorkflowInstance workflowInstance, StepInstance.StepStatus status);
    
    @Query("SELECT si FROM StepInstance si WHERE si.assignedTo = :userId AND si.status = 'PENDING' ORDER BY si.startedAt ASC")
    List<StepInstance> findPendingByAssignedTo(@Param("userId") Long userId);
    
    Optional<StepInstance> findByWorkflowInstanceAndStepDefId(WorkflowInstance workflowInstance, Long stepDefId);
    
    Optional<StepInstance> findByWorkflowInstanceAndStepDef(WorkflowInstance workflowInstance, WorkflowStepDef stepDef);
}

