package com.masaratx.workflow.mapper;

import com.masaratx.workflow.dto.*;
import com.masaratx.workflow.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface WorkflowMapper {
    
    // WorkflowDef mappings
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "parentWorkflow", ignore = true)
    @Mapping(target = "steps", ignore = true)
    @Mapping(target = "views", ignore = true)
    @Mapping(target = "listeners", ignore = true)
    WorkflowDef toEntity(WorkflowDefRequest request);
    
    WorkflowDefResponse toResponse(WorkflowDef workflowDef);
    
    List<WorkflowDefResponse> toResponseList(List<WorkflowDef> workflowDefs);
    
    // WorkflowStepDef mappings
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "workflowDef", ignore = true)
    @Mapping(target = "actions", ignore = true)
    WorkflowStepDef toEntity(WorkflowStepDefRequest request);
    
    WorkflowStepDefResponse toResponse(WorkflowStepDef stepDef);
    
    List<WorkflowStepDefResponse> toStepResponseList(List<WorkflowStepDef> stepDefs);
    
    // WorkflowActionDef mappings
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "stepDef", ignore = true)
    WorkflowActionDef toEntity(WorkflowActionDefRequest request);
    
    WorkflowActionDefResponse toResponse(WorkflowActionDef actionDef);
    
    List<WorkflowActionDefResponse> toActionResponseList(List<WorkflowActionDef> actionDefs);
    
    // WorkflowInstance mappings
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "workflowDef", ignore = true)
    @Mapping(target = "parentInstance", ignore = true)
    @Mapping(target = "steps", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "timelineEvents", ignore = true)
    WorkflowInstance toEntity(WorkflowInstanceRequest request);
    
    @Mapping(target = "workflowCode", source = "workflowDef.code")
    @Mapping(target = "workflowName", source = "workflowDef.name")
    WorkflowInstanceResponse toResponse(WorkflowInstance instance);
    
    List<WorkflowInstanceResponse> toInstanceResponseList(List<WorkflowInstance> instances);
    
    // StepInstance mappings - no direct mapping from DTO, created in service
    
    @Mapping(target = "stepCode", source = "stepDef.stepCode")
    @Mapping(target = "stepName", source = "stepDef.name")
    StepInstanceResponse toResponse(StepInstance stepInstance);
    
    List<StepInstanceResponse> toStepInstanceResponseList(List<StepInstance> stepInstances);
    
    // StepActionInstance mappings
    @Mapping(target = "stepInstance", ignore = true)
    StepActionInstance toEntity(StepActionRequest request);
    
    StepActionInstanceResponse toResponse(StepActionInstance actionInstance);
    
    List<StepActionInstanceResponse> toActionInstanceResponseList(List<StepActionInstance> actionInstances);
    
    // TimelineEvent mappings
    TimelineEventResponse toResponse(TimelineEvent timelineEvent);
    
    List<TimelineEventResponse> toTimelineResponseList(List<TimelineEvent> timelineEvents);
}

