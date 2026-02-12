# masaratx File Management Service

File upload, download, and management service with AWS S3 storage, REST APIs, and Kafka pub/sub support.

## Features

- ✅ **File Upload/Download/Delete** - Complete file lifecycle management
- ✅ **AWS S3 Integration** - Permanent storage in S3 with multi-tenant isolation
- ✅ **REST APIs** - Full RESTful API for file operations
- ✅ **Kafka Pub/Sub** - Async event publishing for file operations
- ✅ **Multi-Tenant Support** - Portal and Organization isolation
- ✅ **File Validation** - Size and extension validation
- ✅ **Presigned URLs** - Generate temporary access URLs
- ✅ **Audit Logging** - Track all file access operations

## API Endpoints

### Upload File
```http
POST /api/files/upload
Content-Type: multipart/form-data
Headers:
  X-Portal-Id: {portalId}
  X-Organization-Id: {organizationId}
  X-User-Id: {userId}
Body:
  file: {multipart file}
  request: {optional JSON with entityType, entityId, description, tags, isPublic}
```

### Get File Metadata
```http
GET /api/files/{fileId}
Headers:
  X-Portal-Id: {portalId}
  X-Organization-Id: {organizationId}
```

### Download File
```http
GET /api/files/{fileId}/download
Headers:
  X-Portal-Id: {portalId}
  X-Organization-Id: {organizationId}
  X-User-Id: {userId}
```

### Delete File
```http
DELETE /api/files/{fileId}
Headers:
  X-Portal-Id: {portalId}
  X-Organization-Id: {organizationId}
  X-User-Id: {userId}
```

### List Files
```http
GET /api/files?entityType={type}&entityId={id}
Headers:
  X-Portal-Id: {portalId}
  X-Organization-Id: {organizationId}
```

### Get Presigned URL
```http
GET /api/files/{fileId}/presigned-url?expirationMinutes=60
Headers:
  X-Portal-Id: {portalId}
  X-Organization-Id: {organizationId}
```

## Using REST Client (RestTemplate)

Other services can communicate with file management using the `FileManagementClient`:

```java
@Autowired
private FileManagementClient fileManagementClient;

// Upload file
FileResponse response = fileManagementClient.uploadFile(
    multipartFile, 
    portalId, 
    organizationId, 
    userId
);

// Download file
InputStream inputStream = fileManagementClient.downloadFile(
    fileId, 
    portalId, 
    organizationId, 
    userId
);

// Delete file
fileManagementClient.deleteFile(fileId, portalId, organizationId, userId);
```

## Kafka Events

The service publishes events to `masaratx.file.events` topic:

- **FILE_UPLOADED** - When a file is successfully uploaded
- **FILE_DOWNLOADED** - When a file is downloaded
- **FILE_DELETED** - When a file is deleted

### Consuming Events

```java
@KafkaListener(topics = "masaratx.file.events", groupId = "your-group")
public void handleFileEvent(String message) {
    // Process file event
}
```

## Configuration

### AWS S3
```yaml
aws:
  s3:
    bucket-name: ${AWS_S3_BUCKET:masaratx-files}
    region: ${AWS_REGION:us-east-1}
    access-key: ${AWS_ACCESS_KEY:}
    secret-key: ${AWS_SECRET_KEY:}
    endpoint: ${AWS_S3_ENDPOINT:} # Optional: for MinIO, LocalStack
```

### File Limits
```yaml
masaratx:
  file:
    max-file-size: 104857600  # 100MB
    allowed-extensions: pdf,doc,docx,xls,xlsx,ppt,pptx,jpg,jpeg,png,gif,zip,rar,txt,csv
```

## S3 Key Structure

Files are stored with the following structure:
```
portals/{portalId}/organizations/{organizationId}/{timestamp}/{uniqueId}_{fileName}
```

This ensures:
- Multi-tenant isolation
- Easy cleanup per organization
- Unique file names

## Database Schema

- `file_metadata` - Main file metadata table
- `file_version` - File version history
- `file_access_log` - Access audit log

## Port

Default port: **8086**

## Dependencies

- AWS SDK for S3
- Spring Kafka
- Spring Web
- PostgreSQL (for metadata)
- Redis (optional, for caching)

