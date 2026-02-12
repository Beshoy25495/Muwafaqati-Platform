package com.masaratx.usermanagement.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.infrastructure.tenant.entity.Branch;
import com.masaratx.infrastructure.tenant.entity.Organization;
import com.masaratx.infrastructure.tenant.repository.BranchRepository;
import com.masaratx.infrastructure.tenant.repository.OrganizationRepository;
import com.masaratx.infrastructure.tenant.repository.PortalRepository;
import com.masaratx.usermanagement.dto.OrganizationCreateRequest;
import com.masaratx.usermanagement.dto.OrganizationResponse;
import com.masaratx.usermanagement.dto.OrganizationUpdateRequest;
import com.masaratx.usermanagement.entity.User;
import com.masaratx.usermanagement.mapper.OrganizationMapper;
import com.masaratx.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for managing organization-related operations.
 * This service handles CRUD operations for organizations and their associated entities.
 *
 * @author Generated
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;
    private final PortalRepository portalRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;

    /**
     * Retrieves an organization by its ID.
     *
     * @param organizationId The ID of the organization to retrieve
     * @return The organization entity
     * @throws BusinessException if organization is not found
     */
    @Transactional(readOnly = true)
    public Organization getInternallyOrganizationById(Long organizationId) {
        log.debug("Retrieving organization with ID: {}", organizationId);

        return organizationRepository.findById(organizationId)
                .orElseThrow(() -> new BusinessException(
                        "Organization not found with ID: " + organizationId,
                        HttpStatus.NOT_FOUND));
    }

    /**
     * Gets the portalId associated with an organization.
     *
     * @param organizationId The ID of the organization
     * @return Optional containing the portalId if organization exists and has a portalId, empty otherwise
     */
    @Transactional(readOnly = true)
    public Optional<Long> getPortalIdByOrganizationId(Long organizationId) {
        log.debug("Retrieving portalId for organization ID: {}", organizationId);

        Optional<Organization> organization = organizationRepository.findById(organizationId);

        if (organization.isEmpty()) {
            log.warn("Organization not found with ID: {}", organizationId);
            return Optional.empty();
        }

        Long portalId = organization.get().getPortalId();
        if (portalId == null) {
            log.warn("Organization with ID {} does not have a portalId", organizationId);
            return Optional.empty();
        }

        return Optional.of(portalId);
    }

    /**
     * Checks if an organization exists.
     *
     * @param organizationId The ID of the organization to check
     * @return true if organization exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean organizationExists(Long organizationId) {
        return organizationRepository.existsById(organizationId);
    }

    /**
     * Creates a new organization.
     *
     * @param request The organization creation request
     * @return The created organization response
     */
    @Transactional
    public OrganizationResponse createOrganization(OrganizationCreateRequest request) {
        log.info("Creating organization with name: {} for portal: {}", request.getName(), request.getPortalId());

        // Validate portal exists
        if (!portalRepository.existsById(request.getPortalId())) {
            throw new BusinessException("Portal not found with ID: " + request.getPortalId(), HttpStatus.NOT_FOUND);
        }

        // Check if organization with same code already exists in the portal
        List<Organization> existingOrgs = organizationRepository.findByPortalId(request.getPortalId());
        boolean codeExists = existingOrgs.stream()
                .anyMatch(org -> request.getCode().equals(org.getCode()) && !org.isDeleted());
        if (codeExists) {
            throw new BusinessException("Organization with code already exists in this portal", HttpStatus.CONFLICT);
        }

        Organization organization = organizationMapper.toEntity(request);
        if (organization.getStatus() == null) {
            organization.setStatus(Organization.OrganizationStatus.ACTIVE);
        }
        organization = organizationRepository.save(organization);

        log.info("Organization created successfully with ID: {}", organization.getId());
        return buildOrganizationResponse(organization);
    }

    /**
     * Retrieves an organization by ID.
     *
     * @param id The organization ID
     * @return The organization response
     */
    @Transactional(readOnly = true)
    public OrganizationResponse getOrganizationById(Long id) {
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));
        return buildOrganizationResponse(organization);
    }

    /**
     * Retrieves all organizations.
     *
     * @return List of all organizations
     */
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getAllOrganizations() {
        return organizationRepository.findAll().stream()
                .map(this::buildOrganizationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all active organizations.
     *
     * @return List of active organizations
     */
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getActiveOrganizations() {
        return organizationRepository.findAll().stream()
                .filter(org -> org.getStatus() == Organization.OrganizationStatus.ACTIVE)
                .map(this::buildOrganizationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves organizations by portal ID.
     *
     * @param portalId The portal ID
     * @return List of organizations for the portal
     */
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getOrganizationsByPortal(Long portalId) {
        return organizationRepository.findByPortalId(portalId).stream()
                .map(this::buildOrganizationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Updates an organization.
     *
     * @param id The organization ID
     * @param request The update request
     * @return The updated organization response
     */
    @Transactional
    public OrganizationResponse updateOrganization(Long id, OrganizationUpdateRequest request) {
        log.info("Updating organization ID: {}", id);

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));

        // Validate portal if being changed
        if (request.getPortalId() != null && !request.getPortalId().equals(organization.getPortalId())) {
            if (!portalRepository.existsById(request.getPortalId())) {
                throw new BusinessException("Portal not found with ID: " + request.getPortalId(), HttpStatus.NOT_FOUND);
            }
        }

        // Check if code is being changed and if new code already exists
        if (request.getCode() != null && !request.getCode().equals(organization.getCode())) {
            Long portalIdToCheck = request.getPortalId() != null ? request.getPortalId() : organization.getPortalId();
            List<Organization> existingOrgs = organizationRepository.findByPortalId(portalIdToCheck);
            boolean codeExists = existingOrgs.stream()
                    .anyMatch(org -> request.getCode().equals(org.getCode())
                            && !org.getId().equals(id)
                            && !org.isDeleted());
            if (codeExists) {
                throw new BusinessException("Organization with code already exists in this portal", HttpStatus.CONFLICT);
            }
        }

        organizationMapper.updateEntityFromRequest(request, organization);
        organization = organizationRepository.save(organization);

        log.info("Organization updated successfully with ID: {}", organization.getId());
        return buildOrganizationResponse(organization);
    }

    /**
     * Deactivates an organization.
     *
     * @param id The organization ID
     */
    @Transactional
    public void deactivateOrganization(Long id) {
        log.info("Deactivating organization ID: {}", id);

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));

        if (organization.getStatus() == Organization.OrganizationStatus.INACTIVE) {
            throw new BusinessException("Organization is already inactive", HttpStatus.BAD_REQUEST);
        }

        organization.setStatus(Organization.OrganizationStatus.INACTIVE);
        organizationRepository.save(organization);

        // Cascade: Deactivate all users under this organization
        List<User> users = userRepository.findByOrganizationId(id).stream()
                .filter(User::getIsActive)
                .peek(user -> user.setIsActive(false))
                .toList();
        if (!users.isEmpty()) {
            userRepository.saveAll(users);
        }

        log.info("Organization deactivated successfully with ID: {} - Affected {} users", id, users.size());
    }

    /**
     * Activates an organization.
     *
     * @param id The organization ID
     */
    @Transactional
    public void activateOrganization(Long id) {
        log.info("Activating organization ID: {}", id);

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));

        if (organization.getStatus() == Organization.OrganizationStatus.ACTIVE) {
            throw new BusinessException("Organization is already active", HttpStatus.BAD_REQUEST);
        }

        organization.setStatus(Organization.OrganizationStatus.ACTIVE);
        organizationRepository.save(organization);

        log.info("Organization activated successfully with ID: {}", id);
    }

    /**
     * Soft deletes an organization.
     *
     * @param id The organization ID
     */
    @Transactional
    public void deleteOrganization(Long id) {
        log.info("Soft deleting organization ID: {}", id);

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));

        if (organization.isDeleted()) {
            throw new BusinessException("Organization is already deleted", HttpStatus.BAD_REQUEST);
        }

        // Soft delete the organization
        organization.softDelete(null);
        organization.setStatus(Organization.OrganizationStatus.INACTIVE);
        organizationRepository.save(organization);

        // Cascade: Soft delete all branches under this organization
        List<Branch> branches = branchRepository.findByOrganizationId(id).stream()
                .filter(branch -> !branch.isDeleted())
                .peek(branch -> {
                    branch.softDelete(null);
                    branch.setIsActive(false);
                })
                .toList();
        if (!branches.isEmpty()) {
            branchRepository.saveAll(branches);
        }

        // Cascade: Soft delete and deactivate all users under this organization
        List<User> users = userRepository.findByOrganizationId(id).stream()
                .filter(u -> !u.isDeleted())
                .peek(user -> {
                    user.softDelete(null);
                    user.setIsActive(false);
                })
                .toList();
        if (!users.isEmpty()) {
            userRepository.saveAll(users);
        }

        log.info("Organization soft deleted successfully with ID: {} - Affected {} branches and {} users",
                id, branches.size(), users.size());
    }

    /**
     * Restores a soft-deleted organization.
     *
     * @param id The organization ID
     */
    @Transactional
    public void restoreOrganization(Long id) {
        log.info("Restoring organization ID: {}", id);

        Organization organization = organizationRepository.findByIdIncludingDeleted(id)
                .orElseThrow(() -> new BusinessException("Organization not found", HttpStatus.NOT_FOUND));

        if (!organization.isDeleted()) {
            throw new BusinessException("Organization is not deleted", HttpStatus.BAD_REQUEST);
        }

        organization.restore();
        organization.setStatus(Organization.OrganizationStatus.ACTIVE);
        organizationRepository.save(organization);

        log.info("Organization restored successfully with ID: {}", id);
    }

    /**
     * Retrieves all deleted organizations.
     *
     * @return List of deleted organizations
     */
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getDeletedOrganizations() {
        return organizationRepository.findAllDeleted().stream()
                .map(this::buildOrganizationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Builds an organization response with additional computed fields.
     *
     * @param organization The organization entity
     * @return The organization response
     */
    private OrganizationResponse buildOrganizationResponse(Organization organization) {
        OrganizationResponse response = organizationMapper.toResponse(organization);
        if (response != null) {
            // Get user count efficiently using database COUNT query
            Long userCount = userRepository.countByOrganizationIdAndNotDeleted(organization.getId());
            response.setCurrentUserCount(userCount);

            // Get branch count for this organization
            // Note: Using findByOrganizationId is still efficient as it's filtered by organizationId
            Long branchCount = branchRepository.findByOrganizationId(organization.getId()).stream()
                    .filter(b -> !b.isDeleted())
                    .count();
            response.setCurrentBranchCount(branchCount);
        }
        return response;
    }
}

