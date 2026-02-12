# Debezium Connector Setup Script for Windows

Write-Host "Setting up Debezium PostgreSQL Connector..." -ForegroundColor Cyan
Write-Host ""

# Wait for Debezium Connect to be ready
Write-Host "Waiting for Debezium Connect to be ready..." -ForegroundColor Yellow
$maxRetries = 30
$retryCount = 0
$isReady = $false

while ($retryCount -lt $maxRetries -and -not $isReady) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8087/connectors" -UseBasicParsing -TimeoutSec 2
        $isReady = $true
        Write-Host "✓ Debezium Connect is ready!" -ForegroundColor Green
    } catch {
        $retryCount++
        Write-Host "  Attempt $retryCount/$maxRetries..." -ForegroundColor Gray
        Start-Sleep -Seconds 2
    }
}

if (-not $isReady) {
    Write-Host "✗ Debezium Connect is not ready. Please check if the service is running." -ForegroundColor Red
    exit 1
}

# Setup PostgreSQL replication
Write-Host ""
Write-Host "Setting up PostgreSQL replication..." -ForegroundColor Yellow
docker exec -i masaratx-postgres psql -U masaratx_user -d masaratx_db -c "CREATE PUBLICATION IF NOT EXISTS masaratx_publication FOR ALL TABLES;"

# Register the connector
Write-Host ""
Write-Host "Registering Debezium connector..." -ForegroundColor Yellow
$connectorJson = Get-Content "connectors\postgres-connector.json" -Raw

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8087/connectors" `
        -Method Post `
        -Body $connectorJson `
        -ContentType "application/json"
    
    Write-Host "✓ Connector registered successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Connector Details:" -ForegroundColor Cyan
    $response | ConvertTo-Json -Depth 10
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "⚠ Connector already exists. Updating..." -ForegroundColor Yellow
        try {
            $response = Invoke-RestMethod -Uri "http://localhost:8087/connectors/masaratx-postgres-connector/config" `
                -Method Put `
                -Body $connectorJson `
                -ContentType "application/json"
            Write-Host "✓ Connector updated successfully!" -ForegroundColor Green
        } catch {
            Write-Host "✗ Failed to update connector: $_" -ForegroundColor Red
            exit 1
        }
    } else {
        Write-Host "✗ Failed to register connector: $_" -ForegroundColor Red
        exit 1
    }
}

# Check connector status
Write-Host ""
Write-Host "Checking connector status..." -ForegroundColor Yellow
try {
    $status = Invoke-RestMethod -Uri "http://localhost:8087/connectors/masaratx-postgres-connector/status" -UseBasicParsing
    Write-Host "Connector Status: $($status.connector.state)" -ForegroundColor Cyan
    if ($status.connector.state -eq "RUNNING") {
        Write-Host "✓ Connector is running!" -ForegroundColor Green
    } else {
        Write-Host "⚠ Connector state: $($status.connector.state)" -ForegroundColor Yellow
        if ($status.connector.state -eq "FAILED") {
            Write-Host "Error: $($status.connector.state)" -ForegroundColor Red
        }
    }
} catch {
    Write-Host "⚠ Could not check connector status: $_" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Setup complete!" -ForegroundColor Green
Write-Host ""
Write-Host "You can monitor CDC events in:" -ForegroundColor Cyan
Write-Host "  - Kafka UI: http://localhost:8089" -ForegroundColor White
Write-Host "  - Kafka topics: masaratx.cdc.*" -ForegroundColor White

