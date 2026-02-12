package com.masaratx.usermanagement.mapper;

import com.masaratx.usermanagement.dto.OrganizationCreateRequest;
import com.masaratx.usermanagement.dto.OrganizationResponse;
import com.masaratx.usermanagement.dto.OrganizationUpdateRequest;
import com.masaratx.infrastructure.tenant.entity.Organization;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrganizationMapper {
    
    Organization toEntity(OrganizationCreateRequest request);
    
    OrganizationResponse toResponse(Organization entity);
    
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(OrganizationUpdateRequest request, @MappingTarget Organization entity);
}

