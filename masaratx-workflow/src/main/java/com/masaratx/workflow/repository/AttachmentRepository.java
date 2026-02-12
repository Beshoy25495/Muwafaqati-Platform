package com.masaratx.workflow.repository;

import com.masaratx.workflow.entity.Attachment;
import com.masaratx.workflow.entity.StepInstance;
import com.masaratx.workflow.entity.WorkflowInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByWorkflowInstance(WorkflowInstance workflowInstance);
    
    List<Attachment> findByStepInstance(StepInstance stepInstance);
}

