# masaratx Infrastructure Module

Shared infrastructure components for cross-cutting concerns across all services.

## Features

### 1. Idempotency

Ensures that duplicate requests with the same idempotency key return the same response, preventing duplicate operations.

#### Usage

Add the `@Idempotent` annotation to your controller methods:

```java
@PostMapping
@Idempotent(expiryHours = 24)
public ResponseEntity<BaseResponse<WorkflowDefResponse>> createWorkflow(
        @Valid @RequestBody WorkflowDefRequest request) {
    // Your implementation
}
```

#### Client Usage

Clients must include an `Idempotency-Key` header in their requests:

```bash
curl -X POST http://localhost:8080/api/workflows \
  -H "Idempotency-Key: unique-key-12345" \
  -H "X-Organization-Id: 1" \
  -H "Content-Type: application/json" \
  -d '{"code": "WF001", "name": "My Workflow"}'
```

#### How It Works

1. **Request Interception**: The `IdempotencyInterceptor` checks for the `Idempotency-Key` header
2. **Key Lookup**: If found, it checks if a cached response exists for that key
3. **Request Matching**: Validates that the request body hash matches the stored hash
4. **Response Caching**: After successful processing, the response is stored with the key
5. **Expiry**: Keys expire after the configured time (default: 24 hours)

#### Configuration

- **expiryHours**: How long the idempotency key remains valid (default: 24)
- **includeBody**: Whether to include request body in hash calculation (default: true)
- **headerName**: Custom header name (default: "Idempotency-Key")

#### Best Practices

1. **Generate Unique Keys**: Use UUIDs or other unique identifiers
2. **Key Scope**: Keys are scoped per organization
3. **Expiry**: Set appropriate expiry times based on your use case
4. **Error Handling**: Failed requests are not cached (only 2xx responses)

## Module Structure

```
masaratx-infrastructure/
├── idempotency/
│   ├── annotation/      # @Idempotent annotation
│   ├── aspect/          # AOP aspect for response caching
│   ├── config/          # Spring configuration
│   ├── entity/          # IdempotencyKey entity
│   ├── interceptor/     # HTTP request interceptor
│   ├── repository/      # Data access layer
│   └── service/         # Business logic
└── ... (future features)
```

## Dependencies

Add to your service's `pom.xml`:

```xml
<dependency>
    <groupId>com.masaratx</groupId>
    <artifactId>masaratx-infrastructure</artifactId>
    <version>${project.version}</version>
</dependency>
```

## Database Migration

The module includes Flyway migrations that will run automatically when the service starts.

## Future Features

This module is designed to host other shared infrastructure concerns:

- Rate limiting
- Distributed caching
- Circuit breakers
- Request/response logging
- Metrics collection
