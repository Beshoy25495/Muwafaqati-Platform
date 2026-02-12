package com.masaratx.usermanagement.mapper;

import com.masaratx.infrastructure.tenant.entity.Portal;
import com.masaratx.usermanagement.dto.PortalCreateRequest;
import com.masaratx.usermanagement.dto.PortalResponse;
import com.masaratx.usermanagement.dto.PortalUpdateRequest;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-31T21:21:59+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class PortalMapperImpl implements PortalMapper {

    @Override
    public Portal toEntity(PortalCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        Portal.PortalBuilder<?, ?> portal = Portal.builder();

        portal.name( request.getName() );
        portal.domain( request.getDomain() );
        portal.subscriptionTier( request.getSubscriptionTier() );
        portal.maxUsers( request.getMaxUsers() );
        portal.subscriptionStart( request.getSubscriptionStart() );
        portal.subscriptionEnd( request.getSubscriptionEnd() );

        return portal.build();
    }

    @Override
    public PortalResponse toResponse(Portal entity) {
        if ( entity == null ) {
            return null;
        }

        PortalResponse.PortalResponseBuilder portalResponse = PortalResponse.builder();

        portalResponse.createdAt( entity.getCreatedAt() );
        portalResponse.deleted( entity.getDeleted() );
        portalResponse.deletedAt( entity.getDeletedAt() );
        portalResponse.domain( entity.getDomain() );
        portalResponse.id( entity.getId() );
        portalResponse.isActive( entity.getIsActive() );
        portalResponse.maxUsers( entity.getMaxUsers() );
        portalResponse.name( entity.getName() );
        portalResponse.subscriptionEnd( entity.getSubscriptionEnd() );
        portalResponse.subscriptionStart( entity.getSubscriptionStart() );
        portalResponse.subscriptionTier( entity.getSubscriptionTier() );
        portalResponse.updatedAt( entity.getUpdatedAt() );

        return portalResponse.build();
    }

    @Override
    public void updateEntityFromRequest(PortalUpdateRequest request, Portal entity) {
        if ( request == null ) {
            return;
        }

        if ( request.getName() != null ) {
            entity.setName( request.getName() );
        }
        if ( request.getDomain() != null ) {
            entity.setDomain( request.getDomain() );
        }
        if ( request.getSubscriptionTier() != null ) {
            entity.setSubscriptionTier( request.getSubscriptionTier() );
        }
        if ( request.getIsActive() != null ) {
            entity.setIsActive( request.getIsActive() );
        }
        if ( request.getMaxUsers() != null ) {
            entity.setMaxUsers( request.getMaxUsers() );
        }
        if ( request.getSubscriptionStart() != null ) {
            entity.setSubscriptionStart( request.getSubscriptionStart() );
        }
        if ( request.getSubscriptionEnd() != null ) {
            entity.setSubscriptionEnd( request.getSubscriptionEnd() );
        }
    }
}
