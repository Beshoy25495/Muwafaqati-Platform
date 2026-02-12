package com.masaratx.usermanagement.mapper;

import com.masaratx.usermanagement.dto.UserCreateRequest;
import com.masaratx.usermanagement.dto.UserResponse;
import com.masaratx.usermanagement.dto.UserUpdateRequest;
import com.masaratx.usermanagement.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-31T22:39:03+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public User toEntity(UserCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        User.UserBuilder<?, ?> user = User.builder();

        user.email( request.getEmail() );
        user.firstName( request.getFirstName() );
        user.lastName( request.getLastName() );

        return user.build();
    }

    @Override
    public UserResponse toResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserResponse.UserResponseBuilder userResponse = UserResponse.builder();

        userResponse.branchId( user.getBranchId() );
        userResponse.createdAt( user.getCreatedAt() );
        userResponse.email( user.getEmail() );
        userResponse.firstName( user.getFirstName() );
        userResponse.id( user.getId() );
        userResponse.isActive( user.getIsActive() );
        userResponse.lastName( user.getLastName() );
        userResponse.organizationId( user.getOrganizationId() );
        userResponse.portalId( user.getPortalId() );
        userResponse.updatedAt( user.getUpdatedAt() );

        userResponse.roles( mapRolesToResponse(user.getRoles()) );

        return userResponse.build();
    }

    @Override
    public void updateEntityFromRequest(UserUpdateRequest request, User user) {
        if ( request == null ) {
            return;
        }

        if ( request.getFirstName() != null ) {
            user.setFirstName( request.getFirstName() );
        }
        if ( request.getIsActive() != null ) {
            user.setIsActive( request.getIsActive() );
        }
        if ( request.getLastName() != null ) {
            user.setLastName( request.getLastName() );
        }
    }
}
