package com.masaratx.workflow.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.workflow.dto.StepActionRequest;
import com.masaratx.workflow.dto.WorkflowInstanceRequest;
import com.masaratx.workflow.dto.WorkflowInstanceResponse;
import com.masaratx.infrastructure.tenant.entity.Organization;
import com.masaratx.infrastructure.tenant.repository.OrganizationRepository;
import com.masaratx.workflow.entity.*;
import com.masaratx.workflow.mapper.WorkflowMapper;
import com.masaratx.workflow.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import com.masaratx.workflow.service.SandboxService;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkflowInstanceService {
    
    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final WorkflowDefRepository workflowDefRepository;
    private final OrganizationRepository organizationRepository;
    private final StepInstanceRepository stepInstanceRepository;
    private final StepActionInstanceRepository stepActionInstanceRepository;
    private final TimelineEventRepository timelineEventRepository;
    private final WorkflowMapper workflowMapper;
    private final AttachmentValidationService attachmentValidationService;
    private final ConditionalParallelStepService conditionalParallelStepService;
    private final SandboxService sandboxService;
    
    @Transactional
    public WorkflowInstanceResponse createInstance(WorkflowInstanceRequest request) {
        log.info("Creating workflow instance for workflow def: {}", request.getWorkflowDefId());
        
        Organization organization = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));
        
        WorkflowDef workflowDef = workflowDefRepository.findById(request.getWorkflowDefId())
                .orElseThrow(() -> new BusinessException("Workflow definition not found", HttpStatus.NOT_FOUND));
        
        if (workflowDef.getStatus() != WorkflowDef.WorkflowStatus.ACTIVE) {
            throw new BusinessException("Workflow is not active", HttpStatus.BAD_REQUEST);
        }
        
        WorkflowInstance instance = workflowMapper.toEntity(request);
        instance.setOrganization(organization);
        instance.setWorkflowDef(workflowDef);
        instance.setStatus(WorkflowInstance.InstanceStatus.IN_PROGRESS);
        
        if (request.getParentInstanceId() != null) {
            WorkflowInstance parent = workflowInstanceRepository.findById(request.getParentInstanceId())
                    .orElseThrow(() -> new BusinessException("Parent instance not found", HttpStatus.NOT_FOUND));
            instance.setParentInstance(parent);
        }
        
        WorkflowInstance saved = workflowInstanceRepository.save(instance);
        
        // Create initial step instances
        createStepInstances(saved, workflowDef);
        
        // Create timeline event
        createTimelineEvent(saved, null, TimelineEvent.EventType.WORKFLOW_STARTED, 
                "Workflow instance started", null);
        
        log.info("Workflow instance created: {}", saved.getId());
        return workflowMapper.toResponse(saved);
    }
    
    @Transactional
    private void createStepInstances(WorkflowInstance instance, WorkflowDef workflowDef) {
        // Use conditional parallel step service to activate initial steps
        // This will evaluate conditions and handle parallel groups properly
        List<StepInstance> activatedSteps = conditionalParallelStepService.activateNextSteps(instance);
        
        // Create timeline events for activated steps
        for (StepInstance stepInstance : activatedSteps) {
            createTimelineEvent(instance, stepInstance, TimelineEvent.EventType.STEP_STARTED,
                    "Step started: " + stepInstance.getStepDef().getName(), null);
        }
    }
    
    @Transactional
    public WorkflowInstanceResponse executeAction(StepActionRequest request) {
        log.info("Executing action: {} on step instance: {}", request.getActionCode(), request.getStepInstanceId());
        
        StepInstance stepInstance = stepInstanceRepository.findById(request.getStepInstanceId())
                .orElseThrow(() -> new BusinessException("Step instance not found", HttpStatus.NOT_FOUND));
        
        if (stepInstance.getStatus() != StepInstance.StepStatus.PENDING && 
            stepInstance.getStatus() != StepInstance.StepStatus.IN_PROGRESS) {
            throw new BusinessException("Step is not in pending or in-progress status", HttpStatus.BAD_REQUEST);
        }
        
        WorkflowInstance workflowInstance = stepInstance.getWorkflowInstance();
        
        // Validate attachments if required
        try {
            attachmentValidationService.validateAttachments(stepInstance);
        } catch (BusinessException e) {
            log.warn("Attachment validation failed for step instance: {}", stepInstance.getId());
            throw e;
        }
        
        // Get action definition to check for business logic
        WorkflowActionDef actionDef = stepInstance.getStepDef().getActions().stream()
                .filter(a -> a.getActionCode().equals(request.getActionCode()))
                .findFirst()
                .orElse(null);
        
        // Execute business logic in sandbox if configured
        if (actionDef != null && actionDef.getBusinessLogicJson() != null && 
            !actionDef.getBusinessLogicJson().trim().isEmpty()) {
            try {
                SandboxService.SandboxExecutionResult result = sandboxService.execute(
                        actionDef.getBusinessLogicJson(),
                        workflowInstance.getData(),
                        workflowInstance.getOrganization().getId());
                
                if (!result.success) {
                    throw new BusinessException(
                            "Business logic execution failed: " + result.error,
                            HttpStatus.INTERNAL_SERVER_ERROR);
                }
                
                // Update workflow data with result if needed
                if (result.data != null && !result.data.isEmpty()) {
                    // TODO: Merge result.data into workflowInstance.getData()
                    log.debug("Business logic executed successfully, result: {}", result.data);
                }
                
            } catch (BusinessException e) {
                throw e;
            } catch (Exception e) {
                log.error("Error executing business logic", e);
                throw new BusinessException(
                        "Failed to execute business logic: " + e.getMessage(),
                        HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }
        
        // Create action instance
        StepActionInstance actionInstance = workflowMapper.toEntity(request);
        actionInstance.setStepInstance(stepInstance);
        stepActionInstanceRepository.save(actionInstance);
        
        // Update step status
        stepInstance.setStatus(StepInstance.StepStatus.COMPLETED);
        stepInstance.setCompletedAt(LocalDateTime.now());
        
        stepInstanceRepository.save(stepInstance);
        
        // Create timeline event
        createTimelineEvent(workflowInstance, stepInstance, TimelineEvent.EventType.ACTION,
                "Action executed: " + request.getActionCode(), request.getActorId());
        
        // Activate next steps based on conditions and parallel groups
        conditionalParallelStepService.activateNextSteps(workflowInstance);
        
        // Check if workflow is complete
        checkAndCompleteWorkflow(workflowInstance);
        
        return workflowMapper.toResponse(workflowInstance);
    }
    
    @Transactional
    private void checkAndCompleteWorkflow(WorkflowInstance instance) {
        List<StepInstance> pendingSteps = stepInstanceRepository.findByWorkflowInstanceAndStatus(
                instance, StepInstance.StepStatus.PENDING);
        
        if (pendingSteps.isEmpty()) {
            instance.setStatus(WorkflowInstance.InstanceStatus.APPROVED);
            instance.setCompletedAt(LocalDateTime.now());
            workflowInstanceRepository.save(instance);
            
            createTimelineEvent(instance, null, TimelineEvent.EventType.WORKFLOW_COMPLETED,
                    "Workflow completed", null);
        }
    }
    
    @Transactional
    private void createTimelineEvent(WorkflowInstance instance, StepInstance stepInstance,
                                   TimelineEvent.EventType eventType, String message, Long actorId) {
        TimelineEvent event = TimelineEvent.builder()
                .organization(instance.getOrganization())
                .workflowInstance(instance)
                .stepInstance(stepInstance)
                .eventType(eventType)
                .message(message)
                .actorId(actorId)
                .build();
        
        timelineEventRepository.save(event);
    }
    
    @Transactional(readOnly = true)
    public WorkflowInstanceResponse getInstanceById(Long id) {
        WorkflowInstance instance = workflowInstanceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Workflow instance not found", HttpStatus.NOT_FOUND));
        
        return workflowMapper.toResponse(instance);
    }
    
    @Transactional(readOnly = true)
    public List<WorkflowInstanceResponse> getInstancesByOrganization(Long organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));
        
        List<WorkflowInstance> instances = workflowInstanceRepository.findByOrganizationAndStatusOrderByStartedAtDesc(
                organization, WorkflowInstance.InstanceStatus.IN_PROGRESS);
        
        return workflowMapper.toInstanceResponseList(instances);
    }
    
    @Transactional(readOnly = true)
    public List<StepInstance> getPendingTasksForUser(Long userId) {
        return stepInstanceRepository.findPendingByAssignedTo(userId);
    }
}

