package com.masaratx.infrastructure.tenant.repository;

import com.masaratx.infrastructure.softdelete.repository.SoftDeleteRepository;
import com.masaratx.infrastructure.tenant.entity.Branch;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends SoftDeleteRepository<Branch, Long> {
    
    /**
     * Find a branch by its code within an organization.
     * @param organizationId The organization ID
     * @param code The branch code
     * @return Optional Branch if found
     */
    Optional<Branch> findByOrganizationIdAndCode(Long organizationId, String code);
    
    /**
     * Check if a branch code exists within an organization.
     * @param organizationId The organization ID
     * @param code The branch code
     * @return true if exists, false otherwise
     */
    boolean existsByOrganizationIdAndCode(Long organizationId, String code);
    
    /**
     * Find all branches for an organization.
     * @param organizationId The organization ID
     * @return List of branches
     */
    List<Branch> findByOrganizationId(Long organizationId);
    
    /**
     * Find all active branches for an organization.
     * @param organizationId The organization ID
     * @return List of active branches
     */
    List<Branch> findByOrganizationIdAndIsActiveTrue(Long organizationId);
}

