package com.masaratx.usermanagement.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.usermanagement.dto.UserCreateRequest;
import com.masaratx.usermanagement.dto.UserResponse;
import com.masaratx.usermanagement.dto.UserUpdateRequest;
import com.masaratx.usermanagement.entity.Role;
import com.masaratx.usermanagement.entity.User;
import com.masaratx.usermanagement.mapper.UserMapper;
import com.masaratx.usermanagement.repository.RoleRepository;
import com.masaratx.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final PortalService portalService;
    private final OrganizationService organizationService;


    @Transactional
    public UserResponse createUser(UserCreateRequest request, Long organizationId, Long branchId) {
        log.info("Creating user with email: {} for organization: {}, branch: {}", request.getEmail(), organizationId, branchId);

        if (userRepository.existsByEmailAndOrganizationId(request.getEmail(), organizationId)) {
            throw new BusinessException("User with email already exists in this organization", HttpStatus.CONFLICT);
        }

        User user = userMapper.toEntity(request);
        user.setOrganizationId(organizationId);
        user.setBranchId(branchId);

        // Get portalId from organization
        Optional<Long> portalIdOpt = organizationService.getPortalIdByOrganizationId(organizationId);
        if (portalIdOpt.isPresent()) {
            Long portalId = portalIdOpt.get();
            user.setPortalId(portalId);
            // Validate user limit for portal
            portalService.validateUserLimit(portalId);
        } else {
            // If organization doesn't have a portalId, throw an error
            throw new BusinessException("Cannot determine portal for new user. Organization does not have an associated portal.", HttpStatus.BAD_REQUEST);
        }
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        // Assign roles to user
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            List<Role> roles = roleRepository.findByIdsAndOrganizationId(
                    new java.util.ArrayList<>(request.getRoleIds()),
                    organizationId);
            if (roles.size() != request.getRoleIds().size()) {
                throw new BusinessException("One or more roles not found or do not belong to this organization", HttpStatus.BAD_REQUEST);
            }
            user.setRoles(new HashSet<>(roles));
        } else {
            user.setRoles(new HashSet<>());
        }

        user = userRepository.save(user);

        log.info("User created successfully with ID: {} with {} roles", user.getId(), user.getRoles().size());
        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id, Long organizationId) {
        User user = userRepository.findById(id)
                .filter(u -> u.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new BusinessException("User not found", HttpStatus.NOT_FOUND));

        // Eagerly fetch roles and privileges
        user.getRoles().size(); // Trigger lazy loading

        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByOrganization(Long organizationId) {
        return userRepository.findByOrganizationId(organizationId).stream()
                .peek(user -> user.getRoles().size()) // Trigger lazy loading
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByBranch(Long branchId) {
        return userRepository.findByBranchId(branchId).stream()
                .peek(user -> user.getRoles().size()) // Trigger lazy loading
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request, Long organizationId) {
        log.info("Updating user ID: {} for organization: {}", id, organizationId);

        User user = userRepository.findById(id)
                .filter(u -> u.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new BusinessException("User not found", HttpStatus.NOT_FOUND));

        userMapper.updateEntityFromRequest(request, user);
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        // Update roles if provided
        if (request.getRoleIds() != null) {
            if (request.getRoleIds().isEmpty()) {
                user.setRoles(new HashSet<>());
            } else {
                List<Role> roles = roleRepository.findByIdsAndOrganizationId(
                        new java.util.ArrayList<>(request.getRoleIds()),
                        organizationId);
                if (roles.size() != request.getRoleIds().size()) {
                    throw new BusinessException("One or more roles not found or do not belong to this organization", HttpStatus.BAD_REQUEST);
                }
                user.setRoles(new HashSet<>(roles));
            }
        }

        user = userRepository.save(user);
        log.info("User updated successfully with ID: {} with {} roles", user.getId(), user.getRoles().size());
        return userMapper.toResponse(user);
    }

    @Transactional
    public void deleteUser(Long id, Long organizationId, Long deletedBy) {
        log.info("Soft deleting user ID: {} for organization: {}", id, organizationId);

        User user = userRepository.findById(id)
                .filter(u -> u.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new BusinessException("User not found", HttpStatus.NOT_FOUND));

        if (user.isDeleted()) {
            throw new BusinessException("User is already deleted", HttpStatus.BAD_REQUEST);
        }

        // Soft delete the user
        user.softDelete(deletedBy);
        user.setIsActive(false); // Also deactivate
        userRepository.save(user);
        log.info("User soft deleted successfully with ID: {}", id);
    }

    @Transactional
    public void restoreUser(Long id, Long organizationId) {
        log.info("Restoring user ID: {} for organization: {}", id, organizationId);

        User user = userRepository.findByIdIncludingDeleted(id)
                .filter(u -> u.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new BusinessException("User not found", HttpStatus.NOT_FOUND));

        if (!user.isDeleted()) {
            throw new BusinessException("User is not deleted", HttpStatus.BAD_REQUEST);
        }

        user.restore();
        user.setIsActive(true); // Reactivate
        userRepository.save(user);
        log.info("User restored successfully with ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getDeletedUsers(Long organizationId) {
        return userRepository.findAllDeleted().stream()
                .filter(user -> user.getOrganizationId().equals(organizationId))
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmailAndOrganization(String email, Long organizationId) {
        return userRepository.findByEmailAndOrganizationId(email, organizationId);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmailOrUsernameAndOrganizationId(String emailOrUserName, Long organizationId) {
        return userRepository.findByEmailOrUsernameAndOrganizationId(emailOrUserName, organizationId);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        // Find by email or username using custom query
        return userRepository.findByEmailOrUsername(usernameOrEmail);
    }
}

