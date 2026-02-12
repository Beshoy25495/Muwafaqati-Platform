# Eureka Server Guide

## Overview
The Eureka Server is a service discovery server that allows microservices to register themselves and discover other services dynamically.

## Running Eureka Server

### Option 1: Using Maven (Recommended)
```bash
cd masaratx-eureka-server
mvn spring-boot:run
```

### Option 2: Using Java
```bash
cd masaratx-eureka-server
mvn clean package
java -jar target/masaratx-eureka-server-1.0.0-SNAPSHOT.jar
```

### Option 3: Using IDE
1. Open the project in your IDE (IntelliJ IDEA, Eclipse, etc.)
2. Navigate to `masaratx-eureka-server/src/main/java/com/masaratx/eureka/MasaratxEurekaServerApplication.java`
3. Run the main method

## Accessing Eureka Dashboard

Once the Eureka server is running, you can access the dashboard at:
- **URL**: http://localhost:8761
- The dashboard shows all registered services and their status

## Enabling Eureka in Services

To enable Eureka service discovery in your services:

### 1. Set Environment Variable
```bash
# Windows PowerShell
$env:EUREKA_ENABLED="true"

# Windows CMD
set EUREKA_ENABLED=true

# Linux/Mac
export EUREKA_ENABLED=true
```

### 2. Or Update application.yml
In each service's `application.yml`, change:
```yaml
eureka:
  client:
    enabled: true  # Change from false to true
    fetch-registry: true
    register-with-eureka: true
```

## Service Registration

When Eureka is enabled, services will automatically:
1. Register themselves with the Eureka server
2. Discover other services by name (e.g., `masaratx-user-management`)
3. Use service discovery instead of direct URLs

## Disabling Eureka

To disable Eureka and use direct URLs:
```bash
# Windows PowerShell
$env:EUREKA_ENABLED="false"

# Or set in application.yml
eureka:
  client:
    enabled: false
```

## Port Configuration

Default port: **8761**

To change the port, update `masaratx-eureka-server/src/main/resources/application.yml`:
```yaml
server:
  port: 8761  # Change to your desired port
```

## Troubleshooting

### Services not registering
1. Ensure Eureka server is running
2. Check that `eureka.client.enabled=true` in service configuration
3. Verify the service can reach Eureka at `http://localhost:8761`

### Connection refused
- Make sure Eureka server is started before other services
- Check firewall settings
- Verify port 8761 is not in use by another application

## Order of Service Startup

When using Eureka, start services in this order:
1. **Eureka Server** (port 8761)
2. **Config Server** (if used, port 8888)
3. **Other microservices** (auth, user-management, etc.)
4. **Gateway** (port 8080)

