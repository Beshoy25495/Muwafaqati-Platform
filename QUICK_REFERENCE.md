# masaratx Platform - Quick Reference Card

## 🚀 Quick Start (5 Steps)

```powershell
# 1. Start Docker Desktop
# 2. Navigate to project
cd c:\bwagih\B.W_data\masary-platform

# 3. Start infrastructure
docker-compose up -d

# 4. Wait for services (2-3 minutes)
docker-compose ps

# 5. Setup Debezium
cd debezium
.\setup-connector.ps1
```

## 📋 Service Ports

| Service | Port | URL |
|---------|------|-----|
| PostgreSQL | 5432 | localhost:5432 |
| PostgreSQL Config | 5433 | localhost:5433 |
| Kafka | 9092 | localhost:9092 |
| Kafka UI | 8089 | http://localhost:8089 |
| Debezium | 8087 | http://localhost:8087 |
| Elasticsearch | 9200 | http://localhost:9200 |
| Kibana | 5601 | http://localhost:5601 |
| Gateway | 8080 | http://localhost:8080 |

## 🔑 Database Credentials

- **Host:** localhost
- **Port:** 5432 (main) / 5433 (config)
- **Database:** masaratx_db / masaratx_config_db
- **Username:** masaratx_user
- **Password:** masaratx_pass

## ⚡ Common Commands

```powershell
# Check services
docker-compose ps

# View logs
docker-compose logs [service-name]

# Restart service
docker-compose restart [service-name]

# Stop all
docker-compose down

# Build project
mvn clean install -DskipTests

# Run service
cd masaratx-gateway && mvn spring-boot:run
```

## 🔧 Troubleshooting

```powershell
# Kafka cluster ID mismatch
docker-compose stop kafka
docker volume rm masary-platform_kafka_data
docker-compose up -d kafka

# PostgreSQL user missing
docker-compose down
docker volume rm masary-platform_postgres_data
docker-compose up -d postgres postgres-config

# Check service health
docker-compose ps
docker-compose logs [service-name]
```

## 📚 Full Documentation

See [STARTUP_GUIDE.md](STARTUP_GUIDE.md) for complete step-by-step instructions.

