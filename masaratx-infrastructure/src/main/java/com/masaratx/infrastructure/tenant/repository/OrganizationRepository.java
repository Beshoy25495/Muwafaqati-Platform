package com.masaratx.infrastructure.tenant.repository;

import com.masaratx.infrastructure.softdelete.repository.SoftDeleteRepository;
import com.masaratx.infrastructure.tenant.entity.Organization;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepository extends SoftDeleteRepository<Organization, Long> {
    
    List<Organization> findByPortalId(Long portalId);
    
    Optional<Organization> findByPortalIdAndCode(Long portalId, String code);
    
    @Query("SELECT COUNT(o) FROM Organization o WHERE o.portalId = :portalId AND o.deleted = false")
    Long countActiveOrganizationsByPortalId(@Param("portalId") Long portalId);
    
    boolean existsByPortalIdAndCode(Long portalId, String code);
}

