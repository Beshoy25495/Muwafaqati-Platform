package com.masaratx.workflow.repository;

import com.masaratx.workflow.entity.StepInstance;
import com.masaratx.workflow.entity.TimelineEvent;
import com.masaratx.workflow.entity.WorkflowInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimelineEventRepository extends JpaRepository<TimelineEvent, Long> {
    List<TimelineEvent> findByWorkflowInstanceOrderByCreatedAtAsc(WorkflowInstance workflowInstance);
    
    List<TimelineEvent> findByStepInstanceOrderByCreatedAtAsc(StepInstance stepInstance);
    
    @Query("SELECT te FROM TimelineEvent te WHERE te.workflowInstance = :instance ORDER BY te.createdAt DESC")
    List<TimelineEvent> findByWorkflowInstanceOrderByCreatedAtDesc(@Param("instance") WorkflowInstance instance);
}

