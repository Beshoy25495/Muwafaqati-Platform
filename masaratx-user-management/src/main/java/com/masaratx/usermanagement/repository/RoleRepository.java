package com.masaratx.usermanagement.repository;

import com.masaratx.infrastructure.softdelete.repository.SoftDeleteRepository;
import com.masaratx.usermanagement.entity.Role;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends SoftDeleteRepository<Role, Long> {
    
    Optional<Role> findByCodeAndOrganizationId(String code, Long organizationId);
    
    List<Role> findByOrganizationId(Long organizationId);
    
    List<Role> findByOrganizationIdAndIsActive(Long organizationId, Boolean isActive);
    
    @Query("SELECT r FROM Role r WHERE r.id IN :roleIds AND r.organizationId = :organizationId AND r.deleted = false")
    List<Role> findByIdsAndOrganizationId(@Param("roleIds") List<Long> roleIds, @Param("organizationId") Long organizationId);
}

