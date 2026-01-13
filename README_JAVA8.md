# Centralized Logging System - Java 8 Compatible

A microservices-based centralized logging system built with Java 8 and Spring Boot, featuring event-driven architecture and concurrent programming.

## Prerequisites
- **Java 8** (JDK 1.8)
- **Apache Maven 3.9.8**

## Quick Start

### 1. Build the Project
```bash
cd /home/himanshu/eclipse-workspace/UCO/centralized-logging
mvn clean compile
```

### 2. Start Services (4 separate terminals)

**Terminal 1 - Log Server (Port 8083):**
```bash
mvn exec:java -Dexec.mainClass="org.example.server.LogServerMicroservice"
```

**Terminal 2 - Log Collector (Port 8082):**
```bash
mvn exec:java -Dexec.mainClass="org.example.collector.LogCollectorMicroservice8"
```

**Terminal 3 - Client 1 (Port 8081):**
```bash
mvn exec:java -Dexec.mainClass="org.example.client.ClientMicroservice" -Dexec.args="8081"
```

**Terminal 4 - Client 2 (Port 8084):**
```bash
mvn exec:java -Dexec.mainClass="org.example.client.ClientMicroservice" -Dexec.args="8084"
```

## API Endpoints for Testing

### Query Logs
```bash
# Get all logs
curl -X GET "http://localhost:8083/logs"

# Filter by service
curl -X GET "http://localhost:8083/logs?service=linux_login"
curl -X GET "http://localhost:8083/logs?service=windows_logout"

# Filter by severity
curl -X GET "http://localhost:8083/logs?level=ERROR"
curl -X GET "http://localhost:8083/logs?level=WARN"

# Filter by username
curl -X GET "http://localhost:8083/logs?username=root"

# Filter blacklisted logs
curl -X GET "http://localhost:8083/logs?is.blacklisted=true"

# Combined filters
curl -X GET "http://localhost:8083/logs?service=linux_login&level=WARN&limit=5"
```

### Manual Log Ingestion
```bash
curl -X POST "http://localhost:8083/ingest" \
  -H "Content-Type: application/json" \
  -d '{
    "timestamp": "2025-01-27T10:30:00Z",
    "event.category": "login.audit",
    "event.source.type": "linux",
    "username": "testuser",
    "hostname": "server01",
    "severity": "INFO",
    "raw.message": "<86> server01 sudo: session opened for user testuser",
    "is.blacklisted": false
  }'
```

### Metrics
```bash
# Log Server metrics
curl -X GET "http://localhost:8083/metrics"

# Log Collector metrics
curl -X GET "http://localhost:8082/metrics"
```

## Service Ports
- **Log Server**: http://localhost:8083
- **Log Collector**: http://localhost:8082
- **Client 1**: http://localhost:8081
- **Client 2**: http://localhost:8084
- **UDP Logs**: port 9999

## Expected Flow
1. Clients generate logs every 1.5 seconds
2. Logs sent via UDP to Collector (port 9999)
3. Collector parses, enriches, and forwards to Server
4. Server stores logs and provides REST API
5. Query logs using various filters

## Run Tests
```bash
mvn test
```