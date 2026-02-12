package com.masaratx.workflow.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.workflow.dto.WorkflowDefRequest;
import com.masaratx.workflow.dto.WorkflowDefResponse;
import com.masaratx.infrastructure.tenant.entity.Organization;
import com.masaratx.infrastructure.tenant.repository.OrganizationRepository;
import com.masaratx.workflow.entity.WorkflowDef;
import com.masaratx.workflow.mapper.WorkflowMapper;
import com.masaratx.workflow.repository.WorkflowDefRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkflowService {
    
    private final WorkflowDefRepository workflowDefRepository;
    private final OrganizationRepository organizationRepository;
    private final WorkflowMapper workflowMapper;
    
    @Transactional
    public WorkflowDefResponse createWorkflow(WorkflowDefRequest request) {
        log.info("Creating workflow: {}", request.getCode());
        
        Organization organization = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));
        
        if (workflowDefRepository.existsByOrganizationAndCode(organization, request.getCode())) {
            throw new BusinessException("Workflow with code already exists", HttpStatus.BAD_REQUEST);
        }
        
        WorkflowDef workflowDef = workflowMapper.toEntity(request);
        workflowDef.setOrganization(organization);
        workflowDef.setStatus(WorkflowDef.WorkflowStatus.DRAFT);
        
        if (request.getParentWorkflowId() != null) {
            WorkflowDef parent = workflowDefRepository.findById(request.getParentWorkflowId())
                    .orElseThrow(() -> new BusinessException("Parent workflow not found", HttpStatus.NOT_FOUND));
            workflowDef.setParentWorkflow(parent);
        }
        
        WorkflowDef saved = workflowDefRepository.save(workflowDef);
        log.info("Workflow created successfully: {}", saved.getId());
        
        return workflowMapper.toResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public WorkflowDefResponse getWorkflowById(Long id) {
        WorkflowDef workflowDef = workflowDefRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Workflow not found", HttpStatus.NOT_FOUND));
        
        return workflowMapper.toResponse(workflowDef);
    }
    
    @Transactional(readOnly = true)
    public List<WorkflowDefResponse> getWorkflowsByOrganization(Long organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));
        
        List<WorkflowDef> workflows = workflowDefRepository.findByOrganizationAndStatus(
                organization, WorkflowDef.WorkflowStatus.ACTIVE);
        
        return workflowMapper.toResponseList(workflows);
    }
    
    @Transactional(readOnly = true)
    public WorkflowDefResponse getWorkflowByCode(Long organizationId, String code) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));
        
        WorkflowDef workflowDef = workflowDefRepository.findActiveByOrganizationAndCode(organization, code)
                .orElseThrow(() -> new BusinessException("Workflow not found", HttpStatus.NOT_FOUND));
        
        return workflowMapper.toResponse(workflowDef);
    }
    
    @Transactional
    public WorkflowDefResponse activateWorkflow(Long id) {
        WorkflowDef workflowDef = workflowDefRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Workflow not found", HttpStatus.NOT_FOUND));
        
        workflowDef.setStatus(WorkflowDef.WorkflowStatus.ACTIVE);
        WorkflowDef saved = workflowDefRepository.save(workflowDef);
        
        return workflowMapper.toResponse(saved);
    }
    
    @Transactional
    public void deleteWorkflow(Long id) {
        WorkflowDef workflowDef = workflowDefRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Workflow not found", HttpStatus.NOT_FOUND));
        
        workflowDefRepository.delete(workflowDef);
        log.info("Workflow deleted: {}", id);
    }
}

