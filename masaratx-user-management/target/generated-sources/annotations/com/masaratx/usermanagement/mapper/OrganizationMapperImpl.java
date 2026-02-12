package com.masaratx.usermanagement.mapper;

import com.masaratx.infrastructure.tenant.entity.Organization;
import com.masaratx.usermanagement.dto.OrganizationCreateRequest;
import com.masaratx.usermanagement.dto.OrganizationResponse;
import com.masaratx.usermanagement.dto.OrganizationUpdateRequest;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-31T21:21:59+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class OrganizationMapperImpl implements OrganizationMapper {

    @Override
    public Organization toEntity(OrganizationCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        Organization.OrganizationBuilder<?, ?> organization = Organization.builder();

        organization.portalId( request.getPortalId() );
        organization.code( request.getCode() );
        organization.name( request.getName() );
        organization.status( request.getStatus() );

        return organization.build();
    }

    @Override
    public OrganizationResponse toResponse(Organization entity) {
        if ( entity == null ) {
            return null;
        }

        OrganizationResponse.OrganizationResponseBuilder organizationResponse = OrganizationResponse.builder();

        organizationResponse.code( entity.getCode() );
        organizationResponse.createdAt( entity.getCreatedAt() );
        organizationResponse.deleted( entity.getDeleted() );
        organizationResponse.deletedAt( entity.getDeletedAt() );
        organizationResponse.id( entity.getId() );
        organizationResponse.name( entity.getName() );
        organizationResponse.portalId( entity.getPortalId() );
        organizationResponse.status( entity.getStatus() );
        organizationResponse.updatedAt( entity.getUpdatedAt() );

        return organizationResponse.build();
    }

    @Override
    public void updateEntityFromRequest(OrganizationUpdateRequest request, Organization entity) {
        if ( request == null ) {
            return;
        }

        if ( request.getPortalId() != null ) {
            entity.setPortalId( request.getPortalId() );
        }
        if ( request.getCode() != null ) {
            entity.setCode( request.getCode() );
        }
        if ( request.getName() != null ) {
            entity.setName( request.getName() );
        }
        if ( request.getStatus() != null ) {
            entity.setStatus( request.getStatus() );
        }
    }
}
