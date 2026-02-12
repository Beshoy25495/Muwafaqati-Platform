package com.masaratx.workflow.repository;

import com.masaratx.workflow.entity.WorkflowDef;
import com.masaratx.workflow.entity.WorkflowStepDef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkflowStepDefRepository extends JpaRepository<WorkflowStepDef, Long> {
    List<WorkflowStepDef> findByWorkflowDefOrderByStepOrderAsc(WorkflowDef workflowDef);
}

