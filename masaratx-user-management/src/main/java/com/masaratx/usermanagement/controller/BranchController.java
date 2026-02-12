package com.masaratx.usermanagement.controller;

import com.masaratx.common.dto.BaseResponse;
import com.masaratx.usermanagement.dto.BranchCreateRequest;
import com.masaratx.usermanagement.dto.BranchResponse;
import com.masaratx.usermanagement.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @PostMapping
    public ResponseEntity<BaseResponse<BranchResponse>> createBranch(
            @Valid @RequestBody BranchCreateRequest request) {
        log.info("Creating branch: {}", request.getName());
        BranchResponse response = branchService.createBranch(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("Branch created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<BranchResponse>> getBranchById(@PathVariable Long id) {
        BranchResponse response = branchService.getBranchById(id);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<BranchResponse>>> getAllBranches() {
        List<BranchResponse> response = branchService.getAllBranches();
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/organization/{organizationId}")
    public ResponseEntity<BaseResponse<List<BranchResponse>>> getBranchesByOrganization(
            @PathVariable Long organizationId,
            @RequestParam(required = false, defaultValue = "false") Boolean activeOnly) {
        List<BranchResponse> response = activeOnly 
            ? branchService.getActiveBranchesByOrganization(organizationId)
            : branchService.getBranchesByOrganization(organizationId);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<BranchResponse>> updateBranch(
            @PathVariable Long id,
            @Valid @RequestBody BranchCreateRequest request) {
        log.info("Updating branch ID: {}", id);
        BranchResponse response = branchService.updateBranch(id, request);
        return ResponseEntity.ok(BaseResponse.success("Branch updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> deleteBranch(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long deletedBy) {
        log.info("Soft deleting branch ID: {}", id);
        Long userId = deletedBy != null ? deletedBy : 0L; // TODO: Get from security context
        branchService.deleteBranch(id, userId);
        return ResponseEntity.ok(BaseResponse.success("Branch deleted successfully", null));
    }

    @PutMapping("/{id}/restore")
    public ResponseEntity<BaseResponse<BranchResponse>> restoreBranch(@PathVariable Long id) {
        log.info("Restoring branch ID: {}", id);
        branchService.restoreBranch(id);
        BranchResponse response = branchService.getBranchById(id);
        return ResponseEntity.ok(BaseResponse.success("Branch restored successfully", response));
    }

    @GetMapping("/deleted")
    public ResponseEntity<BaseResponse<List<BranchResponse>>> getDeletedBranches() {
        List<BranchResponse> response = branchService.getDeletedBranches();
        return ResponseEntity.ok(BaseResponse.success(response));
    }
}

