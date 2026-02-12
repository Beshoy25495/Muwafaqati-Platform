package com.masaratx.workflow.mapper;

import com.masaratx.workflow.dto.StepActionInstanceResponse;
import com.masaratx.workflow.dto.StepActionRequest;
import com.masaratx.workflow.dto.StepInstanceResponse;
import com.masaratx.workflow.dto.TimelineEventResponse;
import com.masaratx.workflow.dto.WorkflowActionDefRequest;
import com.masaratx.workflow.dto.WorkflowActionDefResponse;
import com.masaratx.workflow.dto.WorkflowDefRequest;
import com.masaratx.workflow.dto.WorkflowDefResponse;
import com.masaratx.workflow.dto.WorkflowInstanceRequest;
import com.masaratx.workflow.dto.WorkflowInstanceResponse;
import com.masaratx.workflow.dto.WorkflowStepDefRequest;
import com.masaratx.workflow.dto.WorkflowStepDefResponse;
import com.masaratx.workflow.entity.StepActionInstance;
import com.masaratx.workflow.entity.StepInstance;
import com.masaratx.workflow.entity.TimelineEvent;
import com.masaratx.workflow.entity.WorkflowActionDef;
import com.masaratx.workflow.entity.WorkflowDef;
import com.masaratx.workflow.entity.WorkflowInstance;
import com.masaratx.workflow.entity.WorkflowStepDef;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-31T21:22:03+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class WorkflowMapperImpl implements WorkflowMapper {

    @Override
    public WorkflowDef toEntity(WorkflowDefRequest request) {
        if ( request == null ) {
            return null;
        }

        WorkflowDef.WorkflowDefBuilder workflowDef = WorkflowDef.builder();

        workflowDef.code( request.getCode() );
        workflowDef.name( request.getName() );
        workflowDef.version( request.getVersion() );

        return workflowDef.build();
    }

    @Override
    public WorkflowDefResponse toResponse(WorkflowDef workflowDef) {
        if ( workflowDef == null ) {
            return null;
        }

        WorkflowDefResponse.WorkflowDefResponseBuilder workflowDefResponse = WorkflowDefResponse.builder();

        workflowDefResponse.code( workflowDef.getCode() );
        workflowDefResponse.createdAt( workflowDef.getCreatedAt() );
        workflowDefResponse.id( workflowDef.getId() );
        workflowDefResponse.name( workflowDef.getName() );
        if ( workflowDef.getStatus() != null ) {
            workflowDefResponse.status( workflowDef.getStatus().name() );
        }
        workflowDefResponse.steps( toStepResponseList( workflowDef.getSteps() ) );
        workflowDefResponse.version( workflowDef.getVersion() );

        return workflowDefResponse.build();
    }

    @Override
    public List<WorkflowDefResponse> toResponseList(List<WorkflowDef> workflowDefs) {
        if ( workflowDefs == null ) {
            return null;
        }

        List<WorkflowDefResponse> list = new ArrayList<WorkflowDefResponse>( workflowDefs.size() );
        for ( WorkflowDef workflowDef : workflowDefs ) {
            list.add( toResponse( workflowDef ) );
        }

        return list;
    }

    @Override
    public WorkflowStepDef toEntity(WorkflowStepDefRequest request) {
        if ( request == null ) {
            return null;
        }

        WorkflowStepDef.WorkflowStepDefBuilder workflowStepDef = WorkflowStepDef.builder();

        if ( request.getApproverType() != null ) {
            workflowStepDef.approverType( Enum.valueOf( WorkflowStepDef.ApproverType.class, request.getApproverType() ) );
        }
        workflowStepDef.approverValue( request.getApproverValue() );
        workflowStepDef.attachmentsJson( request.getAttachmentsJson() );
        workflowStepDef.childWorkflowCode( request.getChildWorkflowCode() );
        workflowStepDef.conditionsJson( request.getConditionsJson() );
        workflowStepDef.isChildWorkflow( request.getIsChildWorkflow() );
        workflowStepDef.name( request.getName() );
        workflowStepDef.parallelGroup( request.getParallelGroup() );
        workflowStepDef.slaHours( request.getSlaHours() );
        workflowStepDef.stepCode( request.getStepCode() );
        workflowStepDef.stepOrder( request.getStepOrder() );

        return workflowStepDef.build();
    }

    @Override
    public WorkflowStepDefResponse toResponse(WorkflowStepDef stepDef) {
        if ( stepDef == null ) {
            return null;
        }

        WorkflowStepDefResponse.WorkflowStepDefResponseBuilder workflowStepDefResponse = WorkflowStepDefResponse.builder();

        workflowStepDefResponse.actions( toActionResponseList( stepDef.getActions() ) );
        if ( stepDef.getApproverType() != null ) {
            workflowStepDefResponse.approverType( stepDef.getApproverType().name() );
        }
        workflowStepDefResponse.approverValue( stepDef.getApproverValue() );
        workflowStepDefResponse.childWorkflowCode( stepDef.getChildWorkflowCode() );
        workflowStepDefResponse.id( stepDef.getId() );
        workflowStepDefResponse.isChildWorkflow( stepDef.getIsChildWorkflow() );
        workflowStepDefResponse.name( stepDef.getName() );
        workflowStepDefResponse.parallelGroup( stepDef.getParallelGroup() );
        workflowStepDefResponse.slaHours( stepDef.getSlaHours() );
        workflowStepDefResponse.stepCode( stepDef.getStepCode() );
        workflowStepDefResponse.stepOrder( stepDef.getStepOrder() );

        return workflowStepDefResponse.build();
    }

    @Override
    public List<WorkflowStepDefResponse> toStepResponseList(List<WorkflowStepDef> stepDefs) {
        if ( stepDefs == null ) {
            return null;
        }

        List<WorkflowStepDefResponse> list = new ArrayList<WorkflowStepDefResponse>( stepDefs.size() );
        for ( WorkflowStepDef workflowStepDef : stepDefs ) {
            list.add( toResponse( workflowStepDef ) );
        }

        return list;
    }

    @Override
    public WorkflowActionDef toEntity(WorkflowActionDefRequest request) {
        if ( request == null ) {
            return null;
        }

        WorkflowActionDef.WorkflowActionDefBuilder workflowActionDef = WorkflowActionDef.builder();

        workflowActionDef.actionCode( request.getActionCode() );
        if ( request.getActionType() != null ) {
            workflowActionDef.actionType( Enum.valueOf( WorkflowActionDef.ActionType.class, request.getActionType() ) );
        }
        workflowActionDef.businessLogicJson( request.getBusinessLogicJson() );
        workflowActionDef.conditionsJson( request.getConditionsJson() );
        workflowActionDef.displayName( request.getDisplayName() );
        workflowActionDef.displayOrder( request.getDisplayOrder() );
        workflowActionDef.nextStepStrategy( request.getNextStepStrategy() );
        workflowActionDef.requiresAttachment( request.getRequiresAttachment() );
        workflowActionDef.requiresComment( request.getRequiresComment() );

        return workflowActionDef.build();
    }

    @Override
    public WorkflowActionDefResponse toResponse(WorkflowActionDef actionDef) {
        if ( actionDef == null ) {
            return null;
        }

        WorkflowActionDefResponse.WorkflowActionDefResponseBuilder workflowActionDefResponse = WorkflowActionDefResponse.builder();

        workflowActionDefResponse.actionCode( actionDef.getActionCode() );
        if ( actionDef.getActionType() != null ) {
            workflowActionDefResponse.actionType( actionDef.getActionType().name() );
        }
        workflowActionDefResponse.displayName( actionDef.getDisplayName() );
        workflowActionDefResponse.displayOrder( actionDef.getDisplayOrder() );
        workflowActionDefResponse.id( actionDef.getId() );
        workflowActionDefResponse.nextStepStrategy( actionDef.getNextStepStrategy() );
        workflowActionDefResponse.requiresAttachment( actionDef.getRequiresAttachment() );
        workflowActionDefResponse.requiresComment( actionDef.getRequiresComment() );

        return workflowActionDefResponse.build();
    }

    @Override
    public List<WorkflowActionDefResponse> toActionResponseList(List<WorkflowActionDef> actionDefs) {
        if ( actionDefs == null ) {
            return null;
        }

        List<WorkflowActionDefResponse> list = new ArrayList<WorkflowActionDefResponse>( actionDefs.size() );
        for ( WorkflowActionDef workflowActionDef : actionDefs ) {
            list.add( toResponse( workflowActionDef ) );
        }

        return list;
    }

    @Override
    public WorkflowInstance toEntity(WorkflowInstanceRequest request) {
        if ( request == null ) {
            return null;
        }

        WorkflowInstance.WorkflowInstanceBuilder workflowInstance = WorkflowInstance.builder();

        workflowInstance.data( request.getData() );

        return workflowInstance.build();
    }

    @Override
    public WorkflowInstanceResponse toResponse(WorkflowInstance instance) {
        if ( instance == null ) {
            return null;
        }

        WorkflowInstanceResponse.WorkflowInstanceResponseBuilder workflowInstanceResponse = WorkflowInstanceResponse.builder();

        workflowInstanceResponse.workflowCode( instanceWorkflowDefCode( instance ) );
        workflowInstanceResponse.workflowName( instanceWorkflowDefName( instance ) );
        workflowInstanceResponse.completedAt( instance.getCompletedAt() );
        workflowInstanceResponse.data( instance.getData() );
        workflowInstanceResponse.id( instance.getId() );
        workflowInstanceResponse.startedAt( instance.getStartedAt() );
        if ( instance.getStatus() != null ) {
            workflowInstanceResponse.status( instance.getStatus().name() );
        }
        workflowInstanceResponse.steps( toStepInstanceResponseList( instance.getSteps() ) );
        workflowInstanceResponse.timelineEvents( toTimelineResponseList( instance.getTimelineEvents() ) );

        return workflowInstanceResponse.build();
    }

    @Override
    public List<WorkflowInstanceResponse> toInstanceResponseList(List<WorkflowInstance> instances) {
        if ( instances == null ) {
            return null;
        }

        List<WorkflowInstanceResponse> list = new ArrayList<WorkflowInstanceResponse>( instances.size() );
        for ( WorkflowInstance workflowInstance : instances ) {
            list.add( toResponse( workflowInstance ) );
        }

        return list;
    }

    @Override
    public StepInstanceResponse toResponse(StepInstance stepInstance) {
        if ( stepInstance == null ) {
            return null;
        }

        StepInstanceResponse.StepInstanceResponseBuilder stepInstanceResponse = StepInstanceResponse.builder();

        stepInstanceResponse.stepCode( stepInstanceStepDefStepCode( stepInstance ) );
        stepInstanceResponse.stepName( stepInstanceStepDefName( stepInstance ) );
        stepInstanceResponse.actions( toActionInstanceResponseList( stepInstance.getActions() ) );
        stepInstanceResponse.assignedTo( stepInstance.getAssignedTo() );
        stepInstanceResponse.completedAt( stepInstance.getCompletedAt() );
        stepInstanceResponse.id( stepInstance.getId() );
        stepInstanceResponse.parallelGroup( stepInstance.getParallelGroup() );
        stepInstanceResponse.startedAt( stepInstance.getStartedAt() );
        if ( stepInstance.getStatus() != null ) {
            stepInstanceResponse.status( stepInstance.getStatus().name() );
        }

        return stepInstanceResponse.build();
    }

    @Override
    public List<StepInstanceResponse> toStepInstanceResponseList(List<StepInstance> stepInstances) {
        if ( stepInstances == null ) {
            return null;
        }

        List<StepInstanceResponse> list = new ArrayList<StepInstanceResponse>( stepInstances.size() );
        for ( StepInstance stepInstance : stepInstances ) {
            list.add( toResponse( stepInstance ) );
        }

        return list;
    }

    @Override
    public StepActionInstance toEntity(StepActionRequest request) {
        if ( request == null ) {
            return null;
        }

        StepActionInstance.StepActionInstanceBuilder stepActionInstance = StepActionInstance.builder();

        stepActionInstance.actionCode( request.getActionCode() );
        stepActionInstance.actorId( request.getActorId() );
        stepActionInstance.comment( request.getComment() );
        stepActionInstance.payloadJson( request.getPayloadJson() );

        return stepActionInstance.build();
    }

    @Override
    public StepActionInstanceResponse toResponse(StepActionInstance actionInstance) {
        if ( actionInstance == null ) {
            return null;
        }

        StepActionInstanceResponse.StepActionInstanceResponseBuilder stepActionInstanceResponse = StepActionInstanceResponse.builder();

        stepActionInstanceResponse.actionCode( actionInstance.getActionCode() );
        stepActionInstanceResponse.actionTime( actionInstance.getActionTime() );
        stepActionInstanceResponse.actorId( actionInstance.getActorId() );
        stepActionInstanceResponse.comment( actionInstance.getComment() );
        stepActionInstanceResponse.id( actionInstance.getId() );
        stepActionInstanceResponse.payloadJson( actionInstance.getPayloadJson() );

        return stepActionInstanceResponse.build();
    }

    @Override
    public List<StepActionInstanceResponse> toActionInstanceResponseList(List<StepActionInstance> actionInstances) {
        if ( actionInstances == null ) {
            return null;
        }

        List<StepActionInstanceResponse> list = new ArrayList<StepActionInstanceResponse>( actionInstances.size() );
        for ( StepActionInstance stepActionInstance : actionInstances ) {
            list.add( toResponse( stepActionInstance ) );
        }

        return list;
    }

    @Override
    public TimelineEventResponse toResponse(TimelineEvent timelineEvent) {
        if ( timelineEvent == null ) {
            return null;
        }

        TimelineEventResponse.TimelineEventResponseBuilder timelineEventResponse = TimelineEventResponse.builder();

        timelineEventResponse.actionCode( timelineEvent.getActionCode() );
        timelineEventResponse.actorId( timelineEvent.getActorId() );
        timelineEventResponse.createdAt( timelineEvent.getCreatedAt() );
        if ( timelineEvent.getEventType() != null ) {
            timelineEventResponse.eventType( timelineEvent.getEventType().name() );
        }
        timelineEventResponse.id( timelineEvent.getId() );
        timelineEventResponse.message( timelineEvent.getMessage() );
        timelineEventResponse.metadataJson( timelineEvent.getMetadataJson() );

        return timelineEventResponse.build();
    }

    @Override
    public List<TimelineEventResponse> toTimelineResponseList(List<TimelineEvent> timelineEvents) {
        if ( timelineEvents == null ) {
            return null;
        }

        List<TimelineEventResponse> list = new ArrayList<TimelineEventResponse>( timelineEvents.size() );
        for ( TimelineEvent timelineEvent : timelineEvents ) {
            list.add( toResponse( timelineEvent ) );
        }

        return list;
    }

    private String instanceWorkflowDefCode(WorkflowInstance workflowInstance) {
        if ( workflowInstance == null ) {
            return null;
        }
        WorkflowDef workflowDef = workflowInstance.getWorkflowDef();
        if ( workflowDef == null ) {
            return null;
        }
        String code = workflowDef.getCode();
        if ( code == null ) {
            return null;
        }
        return code;
    }

    private String instanceWorkflowDefName(WorkflowInstance workflowInstance) {
        if ( workflowInstance == null ) {
            return null;
        }
        WorkflowDef workflowDef = workflowInstance.getWorkflowDef();
        if ( workflowDef == null ) {
            return null;
        }
        String name = workflowDef.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private String stepInstanceStepDefStepCode(StepInstance stepInstance) {
        if ( stepInstance == null ) {
            return null;
        }
        WorkflowStepDef stepDef = stepInstance.getStepDef();
        if ( stepDef == null ) {
            return null;
        }
        String stepCode = stepDef.getStepCode();
        if ( stepCode == null ) {
            return null;
        }
        return stepCode;
    }

    private String stepInstanceStepDefName(StepInstance stepInstance) {
        if ( stepInstance == null ) {
            return null;
        }
        WorkflowStepDef stepDef = stepInstance.getStepDef();
        if ( stepDef == null ) {
            return null;
        }
        String name = stepDef.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }
}
