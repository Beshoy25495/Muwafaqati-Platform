package com.masaratx.usermanagement.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.infrastructure.tenant.entity.Branch;
import com.masaratx.infrastructure.tenant.repository.BranchRepository;
import com.masaratx.usermanagement.dto.BranchCreateRequest;
import com.masaratx.usermanagement.dto.BranchResponse;
import com.masaratx.usermanagement.mapper.BranchMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final BranchMapper branchMapper;

    @Transactional
    public BranchResponse createBranch(BranchCreateRequest request) {
        log.info("Creating branch with name: {} for organization: {}", request.getName(), request.getOrganizationId());

        if (branchRepository.existsByOrganizationIdAndCode(request.getOrganizationId(), request.getCode())) {
            throw new BusinessException("Branch with code already exists in this organization", HttpStatus.CONFLICT);
        }

        Branch branch = branchMapper.toEntity(request);
        branch = branchRepository.save(branch);

        log.info("Branch created successfully with ID: {}", branch.getId());
        return branchMapper.toResponse(branch);
    }

    @Transactional(readOnly = true)
    public BranchResponse getBranchById(Long id) {
        return branchRepository.findById(id)
                .map(branchMapper::toResponse)
                .orElseThrow(() -> new BusinessException("Branch not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> getAllBranches() {
        return branchRepository.findAll().stream()
                .map(branchMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> getBranchesByOrganization(Long organizationId) {
        return branchRepository.findByOrganizationId(organizationId).stream()
                .map(branchMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> getActiveBranchesByOrganization(Long organizationId) {
        return branchRepository.findByOrganizationIdAndIsActiveTrue(organizationId).stream()
                .map(branchMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public BranchResponse updateBranch(Long id, BranchCreateRequest request) {
        log.info("Updating branch ID: {}", id);

        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Branch not found", HttpStatus.NOT_FOUND));

        // Check if code is being changed and if new code already exists
        if (!branch.getCode().equals(request.getCode()) && 
            branchRepository.existsByOrganizationIdAndCode(request.getOrganizationId(), request.getCode())) {
            throw new BusinessException("Branch with code already exists in this organization", HttpStatus.CONFLICT);
        }

        branchMapper.updateEntityFromRequest(request, branch);
        branch = branchRepository.save(branch);

        log.info("Branch updated successfully with ID: {}", branch.getId());
        return branchMapper.toResponse(branch);
    }

    @Transactional
    public void deleteBranch(Long id, Long deletedBy) {
        log.info("Soft deleting branch ID: {}", id);

        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Branch not found", HttpStatus.NOT_FOUND));

        if (branch.isDeleted()) {
            throw new BusinessException("Branch is already deleted", HttpStatus.BAD_REQUEST);
        }

        branch.softDelete(deletedBy);
        branch.setIsActive(false); // Also deactivate
        branchRepository.save(branch);
        log.info("Branch soft deleted successfully with ID: {}", id);
    }

    @Transactional
    public void restoreBranch(Long id) {
        log.info("Restoring branch ID: {}", id);

        Branch branch = branchRepository.findByIdIncludingDeleted(id)
                .orElseThrow(() -> new BusinessException("Branch not found", HttpStatus.NOT_FOUND));

        if (!branch.isDeleted()) {
            throw new BusinessException("Branch is not deleted", HttpStatus.BAD_REQUEST);
        }

        branch.restore();
        branch.setIsActive(true); // Reactivate
        branchRepository.save(branch);
        log.info("Branch restored successfully with ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> getDeletedBranches() {
        return branchRepository.findAllDeleted().stream()
                .map(branchMapper::toResponse)
                .collect(Collectors.toList());
    }
}

