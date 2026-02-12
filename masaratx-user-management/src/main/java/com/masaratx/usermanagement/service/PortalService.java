package com.masaratx.usermanagement.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.usermanagement.dto.PortalCreateRequest;
import com.masaratx.usermanagement.dto.PortalResponse;
import com.masaratx.usermanagement.dto.PortalUpdateRequest;
import com.masaratx.infrastructure.tenant.entity.Organization;
import com.masaratx.infrastructure.tenant.entity.Portal;
import com.masaratx.infrastructure.tenant.repository.OrganizationRepository;
import com.masaratx.infrastructure.tenant.repository.PortalRepository;
import com.masaratx.usermanagement.entity.User;
import com.masaratx.usermanagement.mapper.PortalMapper;
import com.masaratx.usermanagement.repository.UserRepository;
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
public class PortalService {

    private final PortalRepository portalRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final PortalMapper portalMapper;

    @Transactional
    public PortalResponse createPortal(PortalCreateRequest request) {
        log.info("Creating portal with domain: {}", request.getDomain());

        if (portalRepository.existsByDomain(request.getDomain())) {
            throw new BusinessException("Portal with domain already exists", HttpStatus.CONFLICT);
        }

        Portal portal = portalMapper.toEntity(request);
        portal = portalRepository.save(portal);

        log.info("Portal created successfully with ID: {}", portal.getId());
        return buildPortalResponse(portal);
    }

    @Transactional(readOnly = true)
    public PortalResponse getPortalById(Long id) {
        Portal portal = portalRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Portal not found", HttpStatus.NOT_FOUND));
        return buildPortalResponse(portal);
    }

    @Transactional(readOnly = true)
    public List<PortalResponse> getAllPortals() {
        return portalRepository.findAll().stream()
                .map(this::buildPortalResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PortalResponse> getActivePortals() {
        return portalRepository.findByIsActive(true).stream()
                .map(this::buildPortalResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PortalResponse updatePortal(Long id, PortalUpdateRequest request) {
        log.info("Updating portal ID: {}", id);

        Portal portal = portalRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Portal not found", HttpStatus.NOT_FOUND));

        // Check if domain is being changed and if new domain already exists
        if (request.getDomain() != null && !request.getDomain().equals(portal.getDomain())) {
            if (portalRepository.existsByDomain(request.getDomain())) {
                throw new BusinessException("Portal with domain already exists", HttpStatus.CONFLICT);
            }
        }

        portalMapper.updateEntityFromRequest(request, portal);
        portal = portalRepository.save(portal);

        log.info("Portal updated successfully with ID: {}", portal.getId());
        return buildPortalResponse(portal);
    }

    @Transactional
    public void disablePortal(Long id) {
        log.info("Disabling portal ID: {}", id);

        Portal portal = portalRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Portal not found", HttpStatus.NOT_FOUND));

        if (!portal.getIsActive()) {
            throw new BusinessException("Portal is already disabled", HttpStatus.BAD_REQUEST);
        }

        portal.setIsActive(false);
        portalRepository.save(portal);

        // Cascade: Disable all organizations under this portal
        List<Organization> organizations = organizationRepository.findByPortalId(id).stream()
                .filter(org -> org.getStatus() == Organization.OrganizationStatus.ACTIVE)
                .peek(org -> org.setStatus(Organization.OrganizationStatus.INACTIVE))
                .toList();
        if (!organizations.isEmpty()) {
            organizationRepository.saveAll(organizations);
        }

        // Cascade: Deactivate all users under this portal
        List<User> users = userRepository.findByPortalIdAndIsActive(id, true).stream()
                .peek(user -> user.setIsActive(false))
                .toList();
        if (!users.isEmpty()) {
            userRepository.saveAll(users);
        }

        log.info("Portal disabled successfully with ID: {} - Affected {} organizations and {} users",
                id, organizations.size(), users.size());
    }

    @Transactional
    public void enablePortal(Long id) {
        log.info("Enabling portal ID: {}", id);

        Portal portal = portalRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Portal not found", HttpStatus.NOT_FOUND));

        if (portal.getIsActive()) {
            throw new BusinessException("Portal is already enabled", HttpStatus.BAD_REQUEST);
        }

        portal.setIsActive(true);
        portalRepository.save(portal);

        log.info("Portal enabled successfully with ID: {}", id);
    }

    @Transactional
    public void deletePortal(Long id) {
        log.info("Soft deleting portal ID: {}", id);

        Portal portal = portalRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Portal not found", HttpStatus.NOT_FOUND));

        if (portal.isDeleted()) {
            throw new BusinessException("Portal is already deleted", HttpStatus.BAD_REQUEST);
        }

        // Soft delete the portal
        portal.softDelete(null);
        portal.setIsActive(false);
        portalRepository.save(portal);

        // Cascade: Soft delete all organizations under this portal
        List<Organization> organizations = organizationRepository.findByPortalId(id).stream()
                .filter(org -> !org.isDeleted())
                .peek(org -> {
                    org.softDelete(null);
                    org.setStatus(Organization.OrganizationStatus.INACTIVE);
                })
                .toList();
        if (!organizations.isEmpty()) {
            organizationRepository.saveAll(organizations);
        }

        // Cascade: Soft delete and deactivate all users under this portal
        List<User> users = userRepository.findByPortalId(id).stream()
                .filter(u -> !u.isDeleted())
                .peek(user -> {
                    user.softDelete(null);
                    user.setIsActive(false);
                })
                .toList();
        if (!users.isEmpty()) {
            userRepository.saveAll(users);
        }

        log.info("Portal soft deleted successfully with ID: {} - Affected {} organizations and {} users",
                id, organizations.size(), users.size());
    }

    @Transactional
    public void restorePortal(Long id) {
        log.info("Restoring portal ID: {}", id);

        Portal portal = portalRepository.findByIdIncludingDeleted(id)
                .orElseThrow(() -> new BusinessException("Portal not found", HttpStatus.NOT_FOUND));

        if (!portal.isDeleted()) {
            throw new BusinessException("Portal is not deleted", HttpStatus.BAD_REQUEST);
        }

        portal.restore();
        portal.setIsActive(true);
        portalRepository.save(portal);

        log.info("Portal restored successfully with ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<PortalResponse> getDeletedPortals() {
        return portalRepository.findAllDeleted().stream()
                .map(this::buildPortalResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public void validateUserLimit(Long portalId) {
        Portal portal = portalRepository.findById(portalId)
                .orElseThrow(() -> new BusinessException("Portal not found", HttpStatus.NOT_FOUND));

        if (portal.getMaxUsers() != null) {
            // Get user count efficiently using database COUNT query
            Long currentUserCount = userRepository.countByPortalIdAndNotDeleted(portalId);
            if (currentUserCount >= portal.getMaxUsers()) {
                throw new BusinessException(
                        String.format("Portal user limit reached. Maximum users: %d, Current users: %d",
                                portal.getMaxUsers(), currentUserCount),
                        HttpStatus.BAD_REQUEST);
            }
        }
    }

    private PortalResponse buildPortalResponse(Portal portal) {
        PortalResponse response = portalMapper.toResponse(portal);
        if (response != null) {
            // Get user count efficiently using database COUNT query
            Long userCount = userRepository.countByPortalIdAndNotDeleted(portal.getId());
            response.setCurrentUserCount(userCount);
        }
        return response;
    }
}

