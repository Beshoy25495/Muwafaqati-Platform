# masaratx Platform

Smart approval workflows for growing businesses

## 🚀 Getting Started

**New to the project?** Start here:

- 📖 **[Complete Startup Guide](STARTUP_GUIDE.md)** - Step-by-step instructions to run the entire platform
- ⚡ **[Quick Reference](QUICK_REFERENCE.md)** - Quick commands and port reference
- 🔗 **[Connection Details](README-CONNECTION.md)** - Database and service connection information

## Architecture

This is a microservices-based platform built with Spring Boot and Spring Cloud, consisting of the following modules:

### Core Modules

1. **masaratx-common** - Shared utilities and common components
2. **masaratx-gateway** - API Gateway (Spring Cloud Gateway)
3. **masaratx-auth** - Authentication service with JWT
4. **masaratx-user-management** - User and company management
5. **masaratx-workflow** - Workflow designer and approval engine
6. **masaratx-audit** - Audit logging service
7. **masaratx-central-config** - Central configuration server (DB-based)
8. **masaratx-report** - Reporting and analytics service
9. **masaratx-multi-tenant** - Multi-tenant context utilities

## Prerequisites

- Java 17+
- Maven 3.8+
- Docker and Docker Compose

## Infrastructure Setup

### Start Infrastructure Services

```bash
docker-compose up -d
```

This will start:
- PostgreSQL (main database on port 5432, config DB on 5433)
- Redis (port 6379)
- Kafka + Zookeeper (port 9092)
- Debezium Connect (port 8087)
- Elasticsearch (port 9200)
- Logstash (port 5044)
- Kibana (port 5601)
- Eureka (port 8761)
- Kafka UI (port 8089)

### Setup Debezium CDC

1. Wait for all services to be ready:
```bash
docker-compose ps
```

2. Run the setup script:
```bash
cd debezium
chmod +x setup-connector.sh
./setup-connector.sh
```

Or manually:
```bash
curl -i -X POST http://localhost:8087/connectors \
  -H "Accept:application/json" \
  -H "Content-Type:application/json" \
  -d @debezium/connectors/postgres-connector.json
```

### Verify Services

- **PostgreSQL**: `psql -h localhost -U masaratx_user -d masaratx_db`
- **Redis**: `redis-cli -h localhost ping`
- **Kafka**: `docker exec -it masaratx-kafka kafka-topics --list --bootstrap-server localhost:9092`
- **Elasticsearch**: `curl http://localhost:9200/_cluster/health`
- **Kibana**: http://localhost:5601
- **Eureka**: http://localhost:8761
- **Kafka UI**: http://localhost:8089

## Building the Project

```bash
mvn clean install
```

## Running Services

### 1. Start Central Config Server
```bash
cd masaratx-central-config
mvn spring-boot:run
```

### 2. Start Eureka (if not using Docker)
```bash
# Or use Docker Compose
```

### 3. Start Gateway
```bash
cd masaratx-gateway
mvn spring-boot:run
```

### 4. Start Other Services
```bash
# Auth Service
cd masaratx-auth
mvn spring-boot:run

# User Management
cd masaratx-user-management
mvn spring-boot:run

# Workflow Service
cd masaratx-workflow
mvn spring-boot:run

# Audit Service
cd masaratx-audit
mvn spring-boot:run

# Report Service
cd masaratx-report
mvn spring-boot:run
```

## Service Ports

- Gateway: 8080
- Auth: 8081
- User Management: 8082
- Workflow: 8083
- Audit: 8084
- Report: 8085
- Central Config: 8888
- Eureka: 8761

## Environment Variables

Create `.env` file or set environment variables:

```bash
DB_USERNAME=masaratx_user
DB_PASSWORD=masaratx_pass
JWT_SECRET=your-256-bit-secret-key-change-this-in-production
```

## CDC (Change Data Capture)

Debezium is configured to capture changes from:
- `companies`
- `users`
- `workflows`
- `requests`
- `approvals`
- `audit_logs`

CDC events are published to Kafka topics: `masaratx.cdc.*`

## Logging and Observability

- **Logstash** collects logs from Kafka and forwards to Elasticsearch
- **Kibana** provides visualization and dashboards
- **Kafka UI** for monitoring Kafka topics and messages

Access Kibana at: http://localhost:5601

## Database Migrations

Flyway is configured for database migrations. Place SQL scripts in:
- `masaratx-user-management/src/main/resources/db/migration/`
- `masaratx-workflow/src/main/resources/db/migration/`
- `masaratx-audit/src/main/resources/db/migration/`

## Development

### Adding a New Module

1. Create module directory under root
2. Add `pom.xml` with parent reference
3. Add module to root `pom.xml`
4. Create application class
5. Add configuration files

### Testing

```bash
mvn test
```

## Production Considerations

1. Change default passwords
2. Configure proper JWT secret
3. Enable security features
4. Configure proper logging levels
5. Set up monitoring and alerting
6. Configure backup strategies
7. Use external configuration management

## License

Proprietary - masaratx Platform

