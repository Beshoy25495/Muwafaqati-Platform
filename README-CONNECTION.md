# Connection Information

## PostgreSQL Database Connection

### Main Database (masaratx_db)
- **Host:** localhost
- **Port:** 5432
- **Database:** masaratx_db
- **Username:** masaratx_user
- **Password:** masaratx_pass

### Config Database (masaratx_config_db)
- **Host:** localhost
- **Port:** 5433
- **Database:** masaratx_config_db
- **Username:** masaratx_user
- **Password:** masaratx_pass

### DBeaver Connection Steps:
1. Open DBeaver
2. Click "New Database Connection"
3. Select "PostgreSQL"
4. Enter connection details:
   - Host: `localhost`
   - Port: `5432` (for main DB) or `5433` (for config DB)
   - Database: `masaratx_db` or `masaratx_config_db`
   - Username: `masaratx_user`
   - Password: `masaratx_pass`
5. Click "Test Connection" to verify
6. Click "Finish" to save

## Elasticsearch Access

### Browser Access:
- **URL:** http://localhost:9200
- **Health Check:** http://localhost:9200/_cluster/health
- **Cluster Info:** http://localhost:9200/

### Kibana Dashboard:
- **URL:** http://localhost:5601

### Example Queries:
```bash
# Check cluster health
curl http://localhost:9200/_cluster/health

# Get cluster info
curl http://localhost:9200/

# List all indices
curl http://localhost:9200/_cat/indices?v
```

## Kafka UI
- **URL:** http://localhost:8089

## Debezium Connect
- **URL:** http://localhost:8087
- **Connectors API:** http://localhost:8087/connectors

## Starting the Services

```bash
# Start all services
docker-compose up -d

# Check service status
docker-compose ps

# View logs
docker-compose logs -f postgres
docker-compose logs -f elasticsearch

# Stop all services
docker-compose down

# Stop and remove volumes (WARNING: This deletes all data)
docker-compose down -v
```

