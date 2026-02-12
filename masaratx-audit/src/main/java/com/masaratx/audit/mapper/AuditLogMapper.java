package com.masaratx.audit.mapper;

import com.masaratx.audit.dto.AuditLogRequest;
import com.masaratx.audit.dto.AuditLogResponse;
import com.masaratx.audit.entity.AuditLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * MapStruct mapper for AuditLog entity
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AuditLogMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    AuditLog toEntity(AuditLogRequest request);
    
    AuditLogResponse toResponse(AuditLog auditLog);
    
    List<AuditLogResponse> toResponseList(List<AuditLog> auditLogs);
}

