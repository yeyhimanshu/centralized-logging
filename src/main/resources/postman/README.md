# Postman Collection for Centralized Logging System

## Import Instructions

1. **Open Postman**
2. **Click "Import"** (top left corner)
3. **Select "Upload Files"**
4. **Navigate to:** `src/main/resources/postman/`
5. **Select:** `Centralized-Logging-APIs.postman_collection.json`
6. **Click "Import"**

## Collection Structure

### 📁 Log Queries (14 requests)
- Get All Logs
- Filter by Service (linux_login, windows_logout, linux_syslog)
- Filter by Severity (ERROR, WARN, INFO)
- Filter by Username (root, admin)
- Filter by Blacklist Status
- Combined Filters
- Pagination

### 📁 Log Ingestion (3 requests)
- Manual Linux Login Log
- Manual Blacklisted User Log
- Manual Windows Event Log

### 📁 Metrics (2 requests)
- Log Server Metrics (Port 8083)
- Log Collector Metrics (Port 8082)

## Testing Sequence

1. **Start all services** (4 terminals)
2. **Run "Log Server Metrics"** - should show 0 logs initially
3. **Wait 10-15 seconds** for clients to generate logs
4. **Run "Get All Logs"** - should show generated logs
5. **Test filter requests** - try different parameters
6. **Run manual ingestion** - add custom logs
7. **Check metrics again** - verify increased counts

## Service Ports

- **Log Server**: http://localhost:8083
- **Log Collector**: http://localhost:8082
- **Client 1**: http://localhost:8081
- **Client 2**: http://localhost:8084

## Variables

The collection includes environment variables:
- `baseUrl`: http://localhost:8083
- `collectorUrl`: http://localhost:8082

You can modify these if running on different ports.