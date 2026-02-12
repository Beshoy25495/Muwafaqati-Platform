#!/bin/bash

# Wait for Debezium Connect to be ready
echo "Waiting for Debezium Connect to be ready..."
until curl -f http://localhost:8087/connectors 2>/dev/null; do
  sleep 5
done

echo "Debezium Connect is ready!"

# Create PostgreSQL publication and replication slot
echo "Setting up PostgreSQL replication..."
docker exec -i masaratx-postgres psql -U masaratx_user -d masaratx_db <<EOF
-- Create publication for CDC
CREATE PUBLICATION masaratx_publication FOR ALL TABLES;

-- Verify publication
SELECT * FROM pg_publication;
EOF

# Register the connector
echo "Registering Debezium connector..."
curl -i -X POST http://localhost:8087/connectors \
  -H "Accept:application/json" \
  -H "Content-Type:application/json" \
  -d @connectors/postgres-connector.json

# Check connector status
echo "Checking connector status..."
curl http://localhost:8087/connectors/masaratx-postgres-connector/status

echo "Setup complete!"

