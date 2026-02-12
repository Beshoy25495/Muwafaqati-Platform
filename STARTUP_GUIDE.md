# masaratx Platform - Complete Startup Guide

This guide provides step-by-step instructions to run the entire masaratx platform project from scratch.

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [Phase 1: Start Docker Infrastructure Services](#phase-1-start-docker-infrastructure-services)
3. [Phase 2: Setup Debezium CDC Connector](#phase-2-setup-debezium-cdc-connector)
4. [Phase 3: Verify Infrastructure Services](#phase-3-verify-infrastructure-services)
5. [Phase 4: Build and Start Application Services](#phase-4-build-and-start-application-services)
6. [Phase 5: Final Verification](#phase-5-final-verification)
7. [Quick Reference](#quick-reference)
8. [Troubleshooting](#troubleshooting)
9. [Stopping Services](#stopping-services)

---

## Prerequisites

Before starting, ensure you have:
- ✅ **Docker Desktop** installed and running
- ✅ **Java 17+** installed
- ✅ **Maven 3.8+** installed
- ✅ **PowerShell** (Windows) or **Bash** (Linux/Mac)

---

## Phase 1: Start Docker Infrastructure Services

### Step 1: Verify Docker is Running

```powershell
docker ps
```

**If Docker is not running:**
- Start Docker Desktop
- Wait until Docker Desktop is fully started
- Run `docker ps` again to verify

### Step 2: Navigate to Project Directory

```powershell
cd c:\bwagih\B.W_data\masary-platform
```

### Step 3: Start Infrastructure Services (In Order)

The services have dependencies, so they need to start in a specific order. Docker Compose handles this automatically, but if you encounter issues, start them in phases.

#### Option A: Start All at Once (Recommended)

```powershell
docker-compose up -d
```

#### Option B: Start in Phases (If You Encounter Issues)

**Phase 1 - Core Databases:**
```powershell
docker-compose up -d postgres postgres-config
```
⏱️ Wait ~10 seconds for databases to initialize.

**Phase 2 - Zookeeper (Required for Kafka):**
```powershell
docker-compose up -d zookeeper
```
⏱️ Wait ~5 seconds for Zookeeper to be healthy.

**Phase 3 - Kafka (Depends on Zookeeper):**
```powershell
docker-compose up -d kafka
```
⏱️ Wait ~10 seconds for Kafka to be healthy.

**Phase 4 - Elasticsearch:**
```powershell
docker-compose up -d elasticsearch
```
⏱️ Wait ~30 seconds for Elasticsearch to be healthy.

**Phase 5 - Dependent Services:**
```powershell
docker-compose up -d kafka-ui debezium-connect kibana
```

### Step 4: Verify All Services are Healthy

```powershell
docker-compose ps
```

**Expected Status:**
- ✅ `postgres`: **Healthy**
- ✅ `postgres-config`: **Healthy**
- ✅ `zookeeper`: **Healthy**
- ✅ `kafka`: **Healthy**
- ✅ `elasticsearch`: **Healthy**
- ✅ `kafka-ui`: **Running**
- ✅ `debezium-connect`: **Healthy** (may take 30-60 seconds)
- ✅ `kibana`: **Running**

⏱️ **Wait 2-3 minutes** if services are still starting up.

### Step 5: Check Service Logs (If Any Service Fails)

```powershell
# Check specific service logs
docker-compose logs postgres
docker-compose logs kafka
docker-compose logs elasticsearch
docker-compose logs debezium-connect

# Check all logs
docker-compose logs
```

---

## Phase 2: Setup Debezium CDC Connector

### Step 6: Wait for Debezium to be Ready

Check Debezium API:
```powershell
# Wait until this returns 200 OK
curl http://localhost:8087/connectors
```

Or check in browser: **http://localhost:8087/connectors**

### Step 7: Setup PostgreSQL CDC Connector

**Option A: Using PowerShell Script (Windows)**
```powershell
cd debezium
.\setup-connector.ps1
```

**Option B: Manual Setup**
```powershell
$body = Get-Content debezium\connectors\postgres-connector.json -Raw
Invoke-RestMethod -Uri http://localhost:8087/connectors -Method Post -Body $body -ContentType "application/json"
```

**Option C: Using curl**
```bash
curl -i -X POST http://localhost:8087/connectors `
  -H "Accept:application/json" `
  -H "Content-Type:application/json" `
  -d @debezium/connectors/postgres-connector.json
```

### Step 8: Verify Debezium Connector

```powershell
# List connectors
curl http://localhost:8087/connectors

# Check connector status
curl http://localhost:8087/connectors/postgres-connector/status
```

---

## Phase 3: Verify Infrastructure Services

### Step 9: Test Database Connection

```powershell
# Test PostgreSQL main DB
docker exec masaratx-postgres psql -U masaratx_user -d masaratx_db -c "SELECT version();"

# Test PostgreSQL config DB
docker exec masaratx-postgres-config psql -U masaratx_user -d masaratx_config_db -c "SELECT version();"
```

**DBeaver Connection Details:**
- **Host:** `localhost`
- **Port:** `5432` (main DB) or `5433` (config DB)
- **Database:** `masaratx_db` or `masaratx_config_db`
- **Username:** `masaratx_user`
- **Password:** `masaratx_pass`

### Step 10: Test Elasticsearch

```powershell
# Check cluster health
curl http://localhost:9200/_cluster/health

# Get cluster info
curl http://localhost:9200/
```

**Browser Access:** http://localhost:9200

### Step 11: Test Kafka

```powershell
# List topics
docker exec masaratx-kafka kafka-topics --bootstrap-server localhost:9092 --list

# Should show: __consumer_offsets, connect_configs, connect_offsets, connect_statuses
```

### Step 12: Access Web UIs

Open in your browser:
- **Kafka UI:** http://localhost:8089
- **Kibana:** http://localhost:5601
- **Debezium Connect:** http://localhost:8087/connectors
- **Elasticsearch:** http://localhost:9200

---

## Phase 4: Build and Start Application Services

### Step 13: Build the Project

```powershell
# From project root
mvn clean install -DskipTests
```

⏱️ This will build all modules. Wait for completion.

### Step 14: Start Spring Boot Services (In Order)

Start each service in a **separate terminal** or use your IDE:

**1. Central Config Server (Port 8888)**
```powershell
cd masaratx-central-config
mvn spring-boot:run
```
⏱️ Wait until you see: `Started CentralConfigApplication`

**2. Gateway (Port 8080)**
```powershell
cd masaratx-gateway
mvn spring-boot:run
```
⏱️ Wait until you see: `Started GatewayApplication`

**3. Auth Service (Port 8081)**
```powershell
cd masaratx-auth
mvn spring-boot:run
```

**4. User Management (Port 8082)**
```powershell
cd masaratx-user-management
mvn spring-boot:run
```

**5. Workflow Service (Port 8083)**
```powershell
cd masaratx-workflow
mvn spring-boot:run
```

**6. Audit Service (Port 8084)**
```powershell
cd masaratx-audit
mvn spring-boot:run
```

**7. Report Service (Port 8085)**
```powershell
cd masaratx-report
mvn spring-boot:run
```

**8. File Management (If Needed)**
```powershell
cd masaratx-file-management
mvn spring-boot:run
```

---

## Phase 5: Final Verification

### Step 15: Verify All Services are Running

**Check Service Discovery (If Using Eureka):**
- **Eureka Dashboard:** http://localhost:8761
- All services should be registered

**Test API Gateway:**
```powershell
# Health check
curl http://localhost:8080/actuator/health

# Register a test company
curl -X POST http://localhost:8080/api/auth/register `
  -H "Content-Type: application/json" `
  -d '{
    "companyName": "Test Company",
    "adminEmail": "admin@test.com",
    "password": "password123",
    "firstName": "Admin",
    "lastName": "User"
  }'
```

**Check Logs in Kibana:**
1. Open http://localhost:5601
2. Go to **Stack Management > Index Patterns**
3. Create index pattern: `masaratx-logs-*`
4. View logs in **Discover**

**Check Kafka Topics:**
- Open http://localhost:8089
- Verify topics exist: `masaratx-logs`, `masaratx.cdc.*`

---

## Quick Reference

### Service Ports

| Service                 | Port | URL |
|-------------------------|------|-----|
| PostgreSQL (Main)       | 5432 | localhost:5432 |
| PostgreSQL (Config)     | 5433 | localhost:5433 |
| Zookeeper               | 2181 | localhost:2181 |
| Kafka                   | 9092 | localhost:9092 |
| Kafka UI                | 8089 | http://localhost:8089 |
| Debezium Connect        | 8087 | http://localhost:8087 |
| Elasticsearch           | 9200 | http://localhost:9200 |
| Kibana                  | 5601 | http://localhost:5601 |
| Central Config          | 8888 | http://localhost:8888 |
| Gateway                 | 8080 | http://localhost:8080 |
| Auth Service            | 8081 | http://localhost:8081 |
| User Management         | 8082 | http://localhost:8082 |
| Workflow Service        | 8083 | http://localhost:8083 |
| Audit Service           | 8084 | http://localhost:8084 |
| Report Service          | 8085 | http://localhost:8085 |
| file management Service | 8086 | http://localhost:8085 |

### Database Connection Details

**Main Database:**
- Host: `localhost`
- Port: `5432`
- Database: `masaratx_db`
- Username: `masaratx_user`
- Password: `masaratx_pass`

**Config Database:**
- Host: `localhost`
- Port: `5433`
- Database: `masaratx_config_db`
- Username: `masaratx_user`
- Password: `masaratx_pass`

---

## Troubleshooting

### If Docker Services Fail to Start

```powershell
# Stop all services
docker-compose down

# Remove volumes (WARNING: deletes data)
docker-compose down -v

# Restart
docker-compose up -d
```

### If Kafka Has Cluster ID Mismatch

```powershell
docker-compose stop kafka
docker volume rm masary-platform_kafka_data
docker-compose up -d kafka
```

### If PostgreSQL User Doesn't Exist

```powershell
docker-compose down
docker volume rm masary-platform_postgres_data masary-platform_postgres_config_data
docker-compose up -d postgres postgres-config
```

### If Elasticsearch Fails to Start

Check the elasticsearch.yml file exists:
```powershell
# Verify file exists
Test-Path elasticsearch\elasticsearch.yml

# Check Elasticsearch logs
docker-compose logs elasticsearch
```

### Check Service Health

```powershell
# Check all services
docker-compose ps

# Check specific service logs
docker-compose logs [service-name]

# Follow logs in real-time
docker-compose logs -f [service-name]
```

### Port Already in Use

```powershell
# Check what's using the port (Windows)
netstat -ano | findstr :5432

# Stop conflicting service or change port in docker-compose.yml
```

### Database Connection Issues

```powershell
# Verify PostgreSQL is running
docker exec masaratx-postgres psql -U masaratx_user -d masaratx_db -c "SELECT 1;"

# Check connection string in application.yml files
```

---

## Stopping Services

### Stop All Infrastructure

```powershell
docker-compose down
```

### Stop and Remove Volumes (WARNING: Deletes All Data)

```powershell
docker-compose down -v
```

### Stop Spring Boot Services

Press `Ctrl+C` in each terminal running a service.

### Stop Specific Docker Service

```powershell
docker-compose stop [service-name]
```

---

## Startup Checklist

Use this checklist to ensure everything is set up correctly:

- [ ] Docker Desktop is running
- [ ] All Docker services are healthy (`docker-compose ps`)
- [ ] Debezium connector is registered
- [ ] Database connections work (tested with DBeaver or psql)
- [ ] Elasticsearch is accessible (http://localhost:9200)
- [ ] Kafka topics exist (check in Kafka UI)
- [ ] Project is built (`mvn clean install`)
- [ ] All Spring Boot services are running
- [ ] API Gateway responds (http://localhost:8080/actuator/health)
- [ ] Services are registered in Eureka (if applicable)
- [ ] Logs are visible in Kibana

---

## Quick Commands Reference

### Docker Commands

```powershell
# Start all services
docker-compose up -d

# Stop all services
docker-compose down

# View service status
docker-compose ps

# View logs
docker-compose logs [service-name]

# Restart a service
docker-compose restart [service-name]

# Remove volumes and restart
docker-compose down -v
docker-compose up -d
```

### Database Commands

```powershell
# Connect to main database
docker exec -it masaratx-postgres psql -U masaratx_user -d masaratx_db

# Connect to config database
docker exec -it masaratx-postgres-config psql -U masaratx_user -d masaratx_config_db

# List all databases
docker exec masaratx-postgres psql -U masaratx_user -d masaratx_db -c "\l"

# List all tables
docker exec masaratx-postgres psql -U masaratx_user -d masaratx_db -c "\dt"
```

### Kafka Commands

```powershell
# List topics
docker exec masaratx-kafka kafka-topics --bootstrap-server localhost:9092 --list

# Create a topic
docker exec masaratx-kafka kafka-topics --create --bootstrap-server localhost:9092 --topic test-topic

# Describe a topic
docker exec masaratx-kafka kafka-topics --describe --bootstrap-server localhost:9092 --topic test-topic
```

### Maven Commands

```powershell
# Build all modules
mvn clean install

# Build without tests
mvn clean install -DskipTests

# Run a specific service
cd masaratx-gateway
mvn spring-boot:run

# Build and run
mvn clean spring-boot:run
```

---

## Notes

- **First Time Setup:** The first time you run `docker-compose up -d`, it may take 5-10 minutes to download all images and initialize services.
- **Service Dependencies:** Services are configured with health checks and dependencies, so they start in the correct order automatically.
- **Data Persistence:** Data is stored in Docker volumes. Use `docker-compose down -v` only if you want to delete all data.
- **Port Conflicts:** If a port is already in use, either stop the conflicting service or modify the port in `docker-compose.yml`.

---

## Additional Resources

- [Connection Information](README-CONNECTION.md) - Database and service connection details
- [Setup Instructions](SETUP_INSTRUCTIONS.md) - Detailed setup guide
- [Quick Start](QUICK_START.md) - Quick start guide
- [Flyway Migration Guide](FLYWAY_MIGRATION_GUIDE.md) - Database migration guide

---

**Last Updated:** 2025-12-31
**Version:** 1.0

