# masaratx Platform Setup Instructions

## Prerequisites

1. **Docker Desktop** - Must be installed and running
2. **Java 17+** - For running Spring Boot services
3. **Maven 3.8+** - For building the project
4. **Git** - For version control (optional)

## Step 1: Start Infrastructure Services

### Option A: Using PowerShell Script (Recommended)
```powershell
.\start-infrastructure.ps1
```

### Option B: Using Docker Compose Directly
```bash
docker-compose up -d
```

### Verify Services are Running
```powershell
.\verify-services.ps1
```

Or manually:
```bash
docker-compose ps
```

## Step 2: Setup Debezium CDC Connector

After all services are healthy, setup the Debezium connector:

### Option A: Using Script (Linux/Mac)
```bash
cd debezium
chmod +x setup-connector.sh
./setup-connector.sh
```

### Option B: Manual Setup (Windows)
1. Wait for Debezium to be ready (check: http://localhost:8087/connectors)
2. Run the connector registration:
```powershell
$body = Get-Content debezium\connectors\postgres-connector.json -Raw
Invoke-RestMethod -Uri http://localhost:8087/connectors -Method Post -Body $body -ContentType "application/json"
```

### Option C: Using curl (if available)
```bash
curl -i -X POST http://localhost:8087/connectors -H "Accept:application/json" -H "Content-Type:application/json" -d @debezium/connectors/postgres-connector.json
```

## Step 3: Verify Database Setup

Connect to PostgreSQL and verify:
```bash
docker exec -it masaratx-postgres psql -U masaratx_user -d masaratx_db
```

Check if tables exist:
```sql
\dt
SELECT * FROM flyway_schema_history;
```

## Step 4: Build the Project

```bash
mvn clean install
```

## Step 5: Start Spring Boot Services

Start services in this order:

1. **Central Config Server** (port 8888)
```bash
cd masaratx-central-config
mvn spring-boot:run
```

2. **Eureka Service Discovery** (port 8761)
   - Already running in Docker, or start separately

3. **Gateway** (port 8080)
```bash
cd masaratx-gateway
mvn spring-boot:run
```

4. **Auth Service** (port 8081)
```bash
cd masaratx-auth
mvn spring-boot:run
```

5. **User Management** (port 8082)
```bash
cd masaratx-user-management
mvn spring-boot:run
```

6. **Workflow Service** (port 8083)
```bash
cd masaratx-workflow
mvn spring-boot:run
```

7. **Audit Service** (port 8084)
```bash
cd masaratx-audit
mvn spring-boot:run
```

8. **Report Service** (port 8085)
```bash
cd masaratx-report
mvn spring-boot:run
```

## Step 6: Verify Everything is Working

### Check Service Discovery
- Eureka Dashboard: http://localhost:8761
- All services should be registered

### Check Logs in Kibana
- Kibana: http://localhost:5601
- Create index pattern: `masaratx-logs-*`
- View logs from all services

### Check Kafka Topics
- Kafka UI: http://localhost:8089
- Verify topics: `masaratx-logs`, `masaratx.cdc.*`

### Test API Gateway
```bash
# Register a company
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "companyName": "Test Company",
    "adminEmail": "admin@test.com",
    "password": "password123",
    "firstName": "Admin",
    "lastName": "User"
  }'
```

## Troubleshooting

### Docker Services Not Starting

1. **Check Docker is running**:
   ```powershell
   docker ps
   ```

2. **Check service logs**:
   ```bash
   docker-compose logs [service-name]
   ```

3. **Restart a specific service**:
   ```bash
   docker-compose restart [service-name]
   ```

### Port Conflicts

If ports are already in use:
1. Stop conflicting services
2. Or modify ports in `docker-compose.yml`

### Database Connection Issues

1. Verify PostgreSQL is running:
   ```bash
   docker exec -it masaratx-postgres psql -U masaratx_user -d masaratx_db -c "SELECT 1;"
   ```

2. Check connection string in `application.yml`

### Flyway Migration Issues

1. Check migration files are in correct location
2. Verify database user has proper permissions
3. Check logs for migration errors

### Logstash Not Processing Logs

1. Check Logstash logs:
   ```bash
   docker-compose logs logstash
   ```

2. Verify Kafka topic exists:
   ```bash
   docker exec -it masaratx-kafka kafka-topics --list --bootstrap-server localhost:9092
   ```

3. Check Elasticsearch is accessible:
   ```bash
   curl http://localhost:9200/_cluster/health
   ```

## Stopping Services

### Stop All Infrastructure
```powershell
.\stop-infrastructure.ps1
```

Or:
```bash
docker-compose down
```

### Stop and Remove Volumes (WARNING: Deletes all data)
```bash
docker-compose down -v
```

## Environment Variables

Create a `.env` file from `.env.example`:
```bash
cp .env.example .env
```

Update values as needed.

## Next Steps

1. Review the [Flyway Migration Guide](FLYWAY_MIGRATION_GUIDE.md)
2. Check the [README](README.md) for architecture details
3. Start developing your features!

