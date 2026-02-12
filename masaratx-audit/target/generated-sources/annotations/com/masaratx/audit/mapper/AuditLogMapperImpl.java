package com.masaratx.audit.mapper;

import com.masaratx.audit.dto.AuditLogRequest;
import com.masaratx.audit.dto.AuditLogResponse;
import com.masaratx.audit.entity.AuditLog;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-31T21:21:52+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class AuditLogMapperImpl implements AuditLogMapper {

    @Override
    public AuditLog toEntity(AuditLogRequest request) {
        if ( request == null ) {
            return null;
        }

        AuditLog.AuditLogBuilder<?, ?> auditLog = AuditLog.builder();

        auditLog.actionType( request.getActionType() );
        auditLog.branchId( request.getBranchId() );
        auditLog.correlationId( request.getCorrelationId() );
        Map<String, Object> map = request.getDetails();
        if ( map != null ) {
            auditLog.details( new LinkedHashMap<String, Object>( map ) );
        }
        auditLog.deviceName( request.getDeviceName() );
        auditLog.deviceType( request.getDeviceType() );
        auditLog.durationMs( request.getDurationMs() );
        auditLog.entityId( request.getEntityId() );
        auditLog.entityType( request.getEntityType() );
        auditLog.errorMessage( request.getErrorMessage() );
        auditLog.errorStackTrace( request.getErrorStackTrace() );
        auditLog.httpMethod( request.getHttpMethod() );
        auditLog.ipAddress( request.getIpAddress() );
        auditLog.requestBody( request.getRequestBody() );
        Map<String, String> map1 = request.getRequestHeaders();
        if ( map1 != null ) {
            auditLog.requestHeaders( new LinkedHashMap<String, String>( map1 ) );
        }
        auditLog.requestPath( request.getRequestPath() );
        auditLog.requestQueryString( request.getRequestQueryString() );
        auditLog.requestUrl( request.getRequestUrl() );
        auditLog.responseBody( request.getResponseBody() );
        Map<String, String> map2 = request.getResponseHeaders();
        if ( map2 != null ) {
            auditLog.responseHeaders( new LinkedHashMap<String, String>( map2 ) );
        }
        auditLog.responseStatus( request.getResponseStatus() );
        auditLog.sessionId( request.getSessionId() );
        auditLog.userAgent( request.getUserAgent() );
        auditLog.userId( request.getUserId() );

        return auditLog.build();
    }

    @Override
    public AuditLogResponse toResponse(AuditLog auditLog) {
        if ( auditLog == null ) {
            return null;
        }

        AuditLogResponse.AuditLogResponseBuilder auditLogResponse = AuditLogResponse.builder();

        auditLogResponse.actionType( auditLog.getActionType() );
        auditLogResponse.branchId( auditLog.getBranchId() );
        auditLogResponse.correlationId( auditLog.getCorrelationId() );
        auditLogResponse.createdAt( auditLog.getCreatedAt() );
        Map<String, Object> map = auditLog.getDetails();
        if ( map != null ) {
            auditLogResponse.details( new LinkedHashMap<String, Object>( map ) );
        }
        auditLogResponse.deviceName( auditLog.getDeviceName() );
        auditLogResponse.deviceType( auditLog.getDeviceType() );
        auditLogResponse.durationMs( auditLog.getDurationMs() );
        auditLogResponse.entityId( auditLog.getEntityId() );
        auditLogResponse.entityType( auditLog.getEntityType() );
        auditLogResponse.errorMessage( auditLog.getErrorMessage() );
        auditLogResponse.errorStackTrace( auditLog.getErrorStackTrace() );
        auditLogResponse.httpMethod( auditLog.getHttpMethod() );
        auditLogResponse.id( auditLog.getId() );
        auditLogResponse.ipAddress( auditLog.getIpAddress() );
        auditLogResponse.requestBody( auditLog.getRequestBody() );
        Map<String, String> map1 = auditLog.getRequestHeaders();
        if ( map1 != null ) {
            auditLogResponse.requestHeaders( new LinkedHashMap<String, String>( map1 ) );
        }
        auditLogResponse.requestPath( auditLog.getRequestPath() );
        auditLogResponse.requestQueryString( auditLog.getRequestQueryString() );
        auditLogResponse.requestUrl( auditLog.getRequestUrl() );
        auditLogResponse.responseBody( auditLog.getResponseBody() );
        Map<String, String> map2 = auditLog.getResponseHeaders();
        if ( map2 != null ) {
            auditLogResponse.responseHeaders( new LinkedHashMap<String, String>( map2 ) );
        }
        auditLogResponse.responseStatus( auditLog.getResponseStatus() );
        auditLogResponse.sessionId( auditLog.getSessionId() );
        auditLogResponse.userAgent( auditLog.getUserAgent() );
        auditLogResponse.userId( auditLog.getUserId() );

        return auditLogResponse.build();
    }

    @Override
    public List<AuditLogResponse> toResponseList(List<AuditLog> auditLogs) {
        if ( auditLogs == null ) {
            return null;
        }

        List<AuditLogResponse> list = new ArrayList<AuditLogResponse>( auditLogs.size() );
        for ( AuditLog auditLog : auditLogs ) {
            list.add( toResponse( auditLog ) );
        }

        return list;
    }
}
