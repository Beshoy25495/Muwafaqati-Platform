package com.masaratx.filemanagement.repository;

import com.masaratx.infrastructure.softdelete.repository.SoftDeleteRepository;
import com.masaratx.filemanagement.entity.FileMetadata;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileMetadataRepository extends SoftDeleteRepository<FileMetadata, Long> {
    
    List<FileMetadata> findByOrganizationId(Long organizationId);
    
    List<FileMetadata> findByEntityTypeAndEntityId(String entityType, Long entityId);
    
    List<FileMetadata> findByOrganizationIdAndEntityTypeAndEntityId(
            Long organizationId, String entityType, Long entityId);
    
    @Query("SELECT f FROM FileMetadata f WHERE f.organizationId = :organizationId AND f.id = :id")
    Optional<FileMetadata> findByIdAndOrganizationId(@Param("id") Long id, @Param("organizationId") Long organizationId);
    
    List<FileMetadata> findByPortalIdAndOrganizationId(Long portalId, Long organizationId);
    
    List<FileMetadata> findByStorageTypeAndUploadStatusNot(FileMetadata.StorageType storageType, FileMetadata.UploadStatus uploadStatus);
}

