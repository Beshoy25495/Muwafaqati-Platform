package com.masaratx.workflow.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.common.exception.BusinessException;
import com.masaratx.workflow.entity.*;
import com.masaratx.workflow.repository.StepInstanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Service for handling conditional parallel step execution in workflows.
 * 
 * Functionality: Evaluates step conditions and executes steps in parallel groups based on conditions.
 * When: Called when a step completes to determine which steps should be activated next.
 * Where: Used by WorkflowInstanceService to manage step progression and parallel execution.
 * How: Evaluates conditions from stepDef.conditionsJson against workflow data, groups steps by parallelGroup,
 *      and activates eligible steps in parallel.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ConditionalParallelStepService {
    
    private final StepInstanceRepository stepInstanceRepository;
    private final ObjectMapper objectMapper;
    private final ExecutorService executorService = Executors.newCachedThreadPool();
    
    /**
     * Evaluates and activates the next steps based on conditions and parallel groups.
     * 
     * @param workflowInstance The workflow instance to process
     * @return List of activated step instances
     */
    @Transactional
    public List<StepInstance> activateNextSteps(WorkflowInstance workflowInstance) {
        log.info("Evaluating next steps for workflow instance: {}", workflowInstance.getId());
        
        WorkflowDef workflowDef = workflowInstance.getWorkflowDef();
        String workflowData = workflowInstance.getData();
        
        // Get all step definitions sorted by order
        List<WorkflowStepDef> allStepDefs = workflowDef.getSteps().stream()
                .sorted(Comparator.comparing(WorkflowStepDef::getStepOrder))
                .collect(Collectors.toList());
        
        // Get existing step instances
        List<StepInstance> existingSteps = stepInstanceRepository
                .findByWorkflowInstance(workflowInstance);
        
        Map<Long, StepInstance> existingStepsByDefId = existingSteps.stream()
                .collect(Collectors.toMap(
                        s -> s.getStepDef().getId(),
                        s -> s,
                        (s1, s2) -> s1));
        
        // Determine which steps should be activated
        List<WorkflowStepDef> stepsToActivate = determineStepsToActivate(
                allStepDefs, existingStepsByDefId, workflowData);
        
        if (stepsToActivate.isEmpty()) {
            log.debug("No steps to activate for workflow instance: {}", workflowInstance.getId());
            return Collections.emptyList();
        }
        
        // Group steps by parallel group
        Map<String, List<WorkflowStepDef>> stepsByParallelGroup = stepsToActivate.stream()
                .collect(Collectors.groupingBy(
                        step -> step.getParallelGroup() != null ? step.getParallelGroup() : "sequential",
                        LinkedHashMap::new,
                        Collectors.toList()));
        
        // Activate steps: parallel groups execute concurrently, sequential steps execute in order
        List<StepInstance> activatedSteps = new ArrayList<>();
        
        for (Map.Entry<String, List<WorkflowStepDef>> groupEntry : stepsByParallelGroup.entrySet()) {
            String groupName = groupEntry.getKey();
            List<WorkflowStepDef> groupSteps = groupEntry.getValue();
            
            if ("sequential".equals(groupName)) {
                // Sequential steps: activate one at a time, wait for previous to complete
                for (WorkflowStepDef stepDef : groupSteps) {
                    StepInstance stepInstance = activateStep(workflowInstance, stepDef, workflowData);
                    if (stepInstance != null) {
                        activatedSteps.add(stepInstance);
                        // For sequential steps, wait for completion before activating next
                        // (This is handled by the workflow execution flow)
                    }
                }
            } else {
                // Parallel group: activate all steps in the group simultaneously
                List<CompletableFuture<StepInstance>> futures = groupSteps.stream()
                        .map(stepDef -> CompletableFuture.supplyAsync(() -> 
                                activateStep(workflowInstance, stepDef, workflowData), executorService))
                        .collect(Collectors.toList());
                
                // Wait for all parallel steps to be activated
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
                
                futures.forEach(future -> {
                    try {
                        StepInstance stepInstance = future.get();
                        if (stepInstance != null) {
                            activatedSteps.add(stepInstance);
                        }
                    } catch (Exception e) {
                        log.error("Error activating parallel step", e);
                    }
                });
            }
        }
        
        log.info("Activated {} steps for workflow instance: {}", activatedSteps.size(), workflowInstance.getId());
        return activatedSteps;
    }
    
    /**
     * Determines which steps should be activated based on conditions and execution state.
     */
    private List<WorkflowStepDef> determineStepsToActivate(
            List<WorkflowStepDef> allStepDefs,
            Map<Long, StepInstance> existingStepsByDefId,
            String workflowData) {
        
        List<WorkflowStepDef> stepsToActivate = new ArrayList<>();
        
        for (WorkflowStepDef stepDef : allStepDefs) {
            // Skip if step instance already exists
            if (existingStepsByDefId.containsKey(stepDef.getId())) {
                StepInstance existingStep = existingStepsByDefId.get(stepDef.getId());
                
                // If step is already completed or in progress, skip
                if (existingStep.getStatus() == StepInstance.StepStatus.COMPLETED ||
                    existingStep.getStatus() == StepInstance.StepStatus.IN_PROGRESS) {
                    continue;
                }
                
                // If step is cancelled or skipped, skip
                if (existingStep.getStatus() == StepInstance.StepStatus.CANCELLED ||
                    existingStep.getStatus() == StepInstance.StepStatus.SKIPPED) {
                    continue;
                }
            }
            
            // Evaluate conditions if present
            if (stepDef.getConditionsJson() != null && !stepDef.getConditionsJson().trim().isEmpty()) {
                if (!evaluateConditions(stepDef.getConditionsJson(), workflowData)) {
                    log.debug("Step {} conditions not met, skipping activation", stepDef.getStepCode());
                    continue;
                }
            }
            
            // Check if prerequisite steps are completed
            if (!arePrerequisitesMet(stepDef, allStepDefs, existingStepsByDefId)) {
                log.debug("Prerequisites not met for step {}, skipping activation", stepDef.getStepCode());
                continue;
            }
            
            stepsToActivate.add(stepDef);
        }
        
        return stepsToActivate;
    }
    
    /**
     * Evaluates step conditions against workflow data.
     * 
     * Supports various condition types:
     * - Field comparisons (equals, notEquals, greaterThan, lessThan, contains, etc.)
     * - Logical operators (AND, OR, NOT)
     * - Nested conditions
     */
    private boolean evaluateConditions(String conditionsJson, String workflowData) {
        try {
            Map<String, Object> conditions = objectMapper.readValue(conditionsJson,
                    new TypeReference<Map<String, Object>>() {});
            
            Map<String, Object> data = workflowData != null && !workflowData.trim().isEmpty()
                    ? objectMapper.readValue(workflowData, new TypeReference<Map<String, Object>>() {})
                    : Collections.emptyMap();
            
            return evaluateConditionNode(conditions, data);
            
        } catch (Exception e) {
            log.error("Error evaluating conditions", e);
            // On error, default to false (don't activate step)
            return false;
        }
    }
    
    /**
     * Recursively evaluates a condition node (supports nested conditions).
     */
    @SuppressWarnings("unchecked")
    private boolean evaluateConditionNode(Object conditionNode, Map<String, Object> data) {
        if (conditionNode instanceof Map) {
            Map<String, Object> condition = (Map<String, Object>) conditionNode;
            
            // Handle logical operators
            if (condition.containsKey("operator")) {
                String operator = (String) condition.get("operator");
                List<Object> operands = (List<Object>) condition.get("conditions");
                
                switch (operator.toUpperCase()) {
                    case "AND":
                        return operands.stream()
                                .allMatch(op -> evaluateConditionNode(op, data));
                    
                    case "OR":
                        return operands.stream()
                                .anyMatch(op -> evaluateConditionNode(op, data));
                    
                    case "NOT":
                        return operands.size() > 0 && 
                               !evaluateConditionNode(operands.get(0), data);
                    
                    default:
                        log.warn("Unknown logical operator: {}", operator);
                        return false;
                }
            }
            
            // Handle field comparison conditions
            if (condition.containsKey("field") && condition.containsKey("operator")) {
                return evaluateFieldCondition(condition, data);
            }
        }
        
        return false;
    }
    
    /**
     * Evaluates a field comparison condition.
     */
    @SuppressWarnings("unchecked")
    private boolean evaluateFieldCondition(Map<String, Object> condition, Map<String, Object> data) {
        String field = (String) condition.get("field");
        String operator = (String) condition.get("operator");
        Object expectedValue = condition.get("value");
        
        // Get field value from data (supports nested fields like "user.role")
        Object actualValue = getNestedFieldValue(data, field);
        
        if (actualValue == null && expectedValue == null) {
            return "equals".equalsIgnoreCase(operator) || "isNull".equalsIgnoreCase(operator);
        }
        
        if (actualValue == null || expectedValue == null) {
            return "notEquals".equalsIgnoreCase(operator) || "isNotNull".equalsIgnoreCase(operator);
        }
        
        // Convert to comparable types
        Comparable<Object> actual = (Comparable<Object>) actualValue;
        Comparable<Object> expected = (Comparable<Object>) expectedValue;
        
        switch (operator.toLowerCase()) {
            case "equals":
            case "eq":
                return Objects.equals(actualValue, expectedValue);
            
            case "notequals":
            case "ne":
                return !Objects.equals(actualValue, expectedValue);
            
            case "greaterthan":
            case "gt":
                return compareValues(actual, expected) > 0;
            
            case "greaterthanorequal":
            case "gte":
                return compareValues(actual, expected) >= 0;
            
            case "lessthan":
            case "lt":
                return compareValues(actual, expected) < 0;
            
            case "lessthanorequal":
            case "lte":
                return compareValues(actual, expected) <= 0;
            
            case "contains":
                return actualValue.toString().toLowerCase()
                        .contains(expectedValue.toString().toLowerCase());
            
            case "startswith":
                return actualValue.toString().toLowerCase()
                        .startsWith(expectedValue.toString().toLowerCase());
            
            case "endswith":
                return actualValue.toString().toLowerCase()
                        .endsWith(expectedValue.toString().toLowerCase());
            
            case "in":
                if (expectedValue instanceof List) {
                    return ((List<?>) expectedValue).contains(actualValue);
                }
                return false;
            
            case "notin":
                if (expectedValue instanceof List) {
                    return !((List<?>) expectedValue).contains(actualValue);
                }
                return true;
            
            case "isnull":
                return actualValue == null;
            
            case "isnotnull":
                return actualValue != null;
            
            default:
                log.warn("Unknown comparison operator: {}", operator);
                return false;
        }
    }
    
    /**
     * Gets a nested field value from data map (supports dot notation like "user.role").
     */
    @SuppressWarnings("unchecked")
    private Object getNestedFieldValue(Map<String, Object> data, String fieldPath) {
        String[] parts = fieldPath.split("\\.");
        Object current = data;
        
        for (String part : parts) {
            if (current instanceof Map) {
                current = ((Map<String, Object>) current).get(part);
            } else {
                return null;
            }
            
            if (current == null) {
                return null;
            }
        }
        
        return current;
    }
    
    /**
     * Compares two values safely.
     */
    @SuppressWarnings("unchecked")
    private int compareValues(Comparable<Object> a, Comparable<Object> b) {
        try {
            return a.compareTo(b);
        } catch (ClassCastException e) {
            // If types are incompatible, compare as strings
            return a.toString().compareTo(b.toString());
        }
    }
    
    /**
     * Checks if prerequisite steps are completed.
     * Prerequisites are determined by step order - a step can only activate if all previous steps are completed.
     */
    private boolean arePrerequisitesMet(WorkflowStepDef stepDef,
                                       List<WorkflowStepDef> allStepDefs,
                                       Map<Long, StepInstance> existingStepsByDefId) {
        // Get all steps that come before this step in order
        List<WorkflowStepDef> previousSteps = allStepDefs.stream()
                .filter(s -> s.getStepOrder() < stepDef.getStepOrder())
                .collect(Collectors.toList());
        
        // If no previous steps, prerequisites are met
        if (previousSteps.isEmpty()) {
            return true;
        }
        
        // Check if all previous steps in the same parallel group are completed
        // OR if previous steps in different groups are completed
        String currentGroup = stepDef.getParallelGroup();
        
        for (WorkflowStepDef previousStep : previousSteps) {
            StepInstance previousInstance = existingStepsByDefId.get(previousStep.getId());
            
            // If step instance doesn't exist yet, prerequisite not met
            if (previousInstance == null) {
                return false;
            }
            
            // If previous step is in a different parallel group, it must be completed
            String previousGroup = previousStep.getParallelGroup();
            if (previousGroup == null || !previousGroup.equals(currentGroup)) {
                if (previousInstance.getStatus() != StepInstance.StepStatus.COMPLETED) {
                    return false;
                }
            }
            
            // If previous step is in the same parallel group, it can be in progress or completed
            // (parallel steps can run simultaneously)
            if (previousGroup != null && previousGroup.equals(currentGroup)) {
                if (previousInstance.getStatus() == StepInstance.StepStatus.CANCELLED ||
                    previousInstance.getStatus() == StepInstance.StepStatus.SKIPPED) {
                    // If a parallel step was cancelled/skipped, we might still proceed
                    // depending on business logic (for now, we allow it)
                    continue;
                }
            }
        }
        
        return true;
    }
    
    /**
     * Activates a single step instance.
     */
    @Transactional
    private StepInstance activateStep(WorkflowInstance workflowInstance,
                                     WorkflowStepDef stepDef,
                                     String workflowData) {
        try {
            // Check if step instance already exists
            Optional<StepInstance> existing = stepInstanceRepository
                    .findByWorkflowInstanceAndStepDef(workflowInstance, stepDef);
            
            if (existing.isPresent()) {
                StepInstance stepInstance = existing.get();
                
                // If already active, return it
                if (stepInstance.getStatus() == StepInstance.StepStatus.IN_PROGRESS ||
                    stepInstance.getStatus() == StepInstance.StepStatus.PENDING) {
                    return stepInstance;
                }
                
                // If completed, don't reactivate
                if (stepInstance.getStatus() == StepInstance.StepStatus.COMPLETED) {
                    return null;
                }
            }
            
            // Create new step instance
            StepInstance stepInstance = StepInstance.builder()
                    .organization(workflowInstance.getOrganization())
                    .workflowInstance(workflowInstance)
                    .stepDef(stepDef)
                    .status(StepInstance.StepStatus.PENDING)
                    .parallelGroup(stepDef.getParallelGroup())
                    .startedAt(LocalDateTime.now())
                    .build();
            
            // Assign step to approver if configured
            if (stepDef.getApproverType() != null) {
                Long assignedTo = resolveApprover(stepDef, workflowData);
                stepInstance.setAssignedTo(assignedTo);
            }
            
            StepInstance saved = stepInstanceRepository.save(stepInstance);
            
            log.info("Activated step instance: {} for step: {}", saved.getId(), stepDef.getStepCode());
            
            return saved;
            
        } catch (Exception e) {
            log.error("Error activating step: {}", stepDef.getStepCode(), e);
            return null;
        }
    }
    
    /**
     * Resolves the approver for a step based on approver type and value.
     * This is a simplified version - in production, you'd integrate with user/role services.
     */
    private Long resolveApprover(WorkflowStepDef stepDef, String workflowData) {
        // TODO: Integrate with UserService to resolve approvers
        // For now, return null (assignment will be handled elsewhere)
        return null;
    }
}

