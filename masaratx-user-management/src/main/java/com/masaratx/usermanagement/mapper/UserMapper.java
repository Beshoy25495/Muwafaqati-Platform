package com.masaratx.usermanagement.mapper;

import com.masaratx.usermanagement.dto.PrivilegeResponse;
import com.masaratx.usermanagement.dto.RoleResponse;
import com.masaratx.usermanagement.dto.UserCreateRequest;
import com.masaratx.usermanagement.dto.UserResponse;
import com.masaratx.usermanagement.dto.UserUpdateRequest;
import com.masaratx.usermanagement.entity.Privilege;
import com.masaratx.usermanagement.entity.Role;
import com.masaratx.usermanagement.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "portalId", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "branchId", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "roles", ignore = true) // Roles will be set by service layer
    User toEntity(UserCreateRequest request);
    
    @Mapping(target = "roles", expression = "java(mapRolesToResponse(user.getRoles()))")
    UserResponse toResponse(User user);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "portalId", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "branchId", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "roles", ignore = true) // Roles will be updated by service layer
    void updateEntityFromRequest(UserUpdateRequest request, @MappingTarget User user);
    
    default Set<RoleResponse> mapRolesToResponse(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(this::mapRoleToResponse)
                .collect(Collectors.toSet());
    }
    
    default RoleResponse mapRoleToResponse(Role role) {
        if (role == null) return null;
        return RoleResponse.builder()
                .id(role.getId())
                .organizationId(role.getOrganizationId())
                .code(role.getCode())
                .name(role.getName())
                .description(role.getDescription())
                .isActive(role.getIsActive())
                .privileges(mapPrivilegesToResponse(role.getPrivileges()))
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .build();
    }
    
    default Set<PrivilegeResponse> mapPrivilegesToResponse(Set<Privilege> privileges) {
        if (privileges == null) return null;
        return privileges.stream()
                .map(this::mapPrivilegeToResponse)
                .collect(Collectors.toSet());
    }
    
    default PrivilegeResponse mapPrivilegeToResponse(Privilege privilege) {
        if (privilege == null) return null;
        return PrivilegeResponse.builder()
                .id(privilege.getId())
                .code(privilege.getCode())
                .name(privilege.getName())
                .description(privilege.getDescription())
                .resource(privilege.getResource())
                .action(privilege.getAction())
                .createdAt(privilege.getCreatedAt())
                .updatedAt(privilege.getUpdatedAt())
                .build();
    }
}

