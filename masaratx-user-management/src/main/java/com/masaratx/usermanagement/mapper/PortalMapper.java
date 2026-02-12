package com.masaratx.usermanagement.mapper;

import com.masaratx.usermanagement.dto.PortalCreateRequest;
import com.masaratx.usermanagement.dto.PortalResponse;
import com.masaratx.usermanagement.dto.PortalUpdateRequest;
import com.masaratx.infrastructure.tenant.entity.Portal;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PortalMapper {
    
    Portal toEntity(PortalCreateRequest request);
    
    PortalResponse toResponse(Portal entity);
    
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(PortalUpdateRequest request, @MappingTarget Portal entity);
}

