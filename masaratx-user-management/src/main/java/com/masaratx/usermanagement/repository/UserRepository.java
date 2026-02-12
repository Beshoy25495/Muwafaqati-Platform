package com.masaratx.usermanagement.repository;

import com.masaratx.infrastructure.softdelete.repository.SoftDeleteRepository;
import com.masaratx.usermanagement.entity.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends SoftDeleteRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmailAndOrganizationId(String email, Long organizationId);

    @Query("SELECT u FROM User u WHERE ((u.email = :identifier OR u.username = :identifier) AND u.organizationId = :organizationId) AND u.deleted = false")
    Optional<User> findByEmailOrUsernameAndOrganizationId(@Param("identifier") String identifier, @Param("organizationId") Long organizationId);


    @Query("SELECT u FROM User u WHERE (u.email = :identifier OR u.username = :identifier) AND u.deleted = false")
    Optional<User> findByEmailOrUsername(@Param("identifier") String identifier);

    List<User> findByOrganizationId(Long organizationId);

    List<User> findByBranchId(Long branchId);

    List<User> findByOrganizationIdAndIsActive(Long organizationId, Boolean isActive);

    List<User> findByBranchIdAndIsActive(Long branchId, Boolean isActive);

    List<User> findByPortalId(Long portalId);

    List<User> findByPortalIdAndIsActive(Long portalId, Boolean isActive);

    @Query("SELECT COUNT(u) FROM User u WHERE u.portalId = :portalId AND u.deleted = false")
    Long countByPortalIdAndNotDeleted(@Param("portalId") Long portalId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.organizationId = :organizationId AND u.deleted = false")
    Long countByOrganizationIdAndNotDeleted(@Param("organizationId") Long organizationId);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE u.organizationId = :organizationId AND r.id = :roleId")
    List<User> findByOrganizationIdAndRoleId(@Param("organizationId") Long organizationId, @Param("roleId") Long roleId);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE u.branchId = :branchId AND r.id = :roleId")
    List<User> findByBranchIdAndRoleId(@Param("branchId") Long branchId, @Param("roleId") Long roleId);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE u.organizationId = :organizationId AND r.code = :roleCode")
    List<User> findByOrganizationIdAndRoleCode(@Param("organizationId") Long organizationId, @Param("roleCode") String roleCode);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE u.branchId = :branchId AND r.code = :roleCode")
    List<User> findByBranchIdAndRoleCode(@Param("branchId") Long branchId, @Param("roleCode") String roleCode);

    boolean existsByEmailAndOrganizationId(String email, Long organizationId);
}

