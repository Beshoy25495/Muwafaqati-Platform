# masaratx Platform - Quick Start Guide

## Prerequisites Check

Before starting, ensure you have:
- ✅ Docker Desktop installed and running
- ✅ Java 17+ installed
- ✅ Maven 3.8+ installed

## Quick Start (5 Steps)

### Step 1: Start Docker Desktop
Make sure Docker Desktop is running on your machine.

### Step 2: Start Infrastructure
```powershell
.\start-infrastructure.ps1
```

This will start all required services (PostgreSQL, Redis, Kafka, ELK stack, etc.)

### Step 3: Verify Services
```powershell
.\verify-services.ps1
```

Wait until all services show as "Running" (may take 2-3 minutes for all services to be healthy).

### Step 4: Setup Debezium CDC
```powershell
cd debezium
.\setup-connector.ps1
```

### Step 5: Build and Run Services
```bash
# Build all modules
mvn clean install

# Start services (in separate terminals or use IDE)
cd masaratx-central-config && mvn spring-boot:run
cd masaratx-gateway && mvn spring-boot:run
cd masaratx-auth && mvn spring-boot:run
cd masaratx-user-management && mvn spring-boot:run
```

## Verify Everything Works

1. **Check Eureka**: http://localhost:8761 - All services should be registered
2. **Check Kibana**: http://localhost:5601 - Logs should be visible
3. **Check Kafka UI**: http://localhost:8089 - Topics should be created
4. **Test API**: 
   ```bash
   curl http://localhost:8080/api/auth/register -X POST -H "Content-Type: application/json" -d '{"companyName":"Test","adminEmail":"test@test.com","password":"password123","firstName":"Test","lastName":"User"}'
   ```

## Common Issues

### Docker Not Running
- Start Docker Desktop
- Wait for it to fully start
- Run `docker ps` to verify

### Port Already in Use
- Check what's using the port: `netstat -ano | findstr :5432`
- Stop the conflicting service or change port in docker-compose.yml

### Services Not Starting
- Check logs: `docker-compose logs [service-name]`
- Restart: `docker-compose restart [service-name]`

## Next Steps

- Read [SETUP_INSTRUCTIONS.md](SETUP_INSTRUCTIONS.md) for detailed setup
- Review [FLYWAY_MIGRATION_GUIDE.md](FLYWAY_MIGRATION_GUIDE.md) for database migrations
- Check [README.md](README.md) for architecture details

