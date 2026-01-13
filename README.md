# Centralized Logging System

[![Java](https://img.shields.io/badge/Java-8-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.3.12-green.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.9.8-blue.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A microservices-based centralized logging system built with Java 8 and Spring Boot, featuring **event-driven architecture**, **concurrent programming**, and **resource-managed backpressure handling**.

## 🏗️ Architecture

```
┌─────────────────┐    UDP:9999     ┌─────────────────┐    HTTP POST    ┌─────────────────┐
│  Client Service │ ──────────────► │  Log Collector  │ ──────────────► │   Log Server    │
│   (Port 8081)   │                 │   (Port 8082)   │                 │   (Port 8083)   │
└─────────────────┘                 └─────────────────┘                 └─────────────────┘
```

### Components

1. **Client Microservices** - Generate realistic Linux/Windows logs and send via UDP
2. **Log Collector** - Receives, parses, enriches, and forwards logs with backpressure handling
3. **Central Log Server** - Stores logs and provides RESTful query API with filtering

## ✨ Key Features

- 🚀 **Event-Driven Architecture** with concurrent processing
- 🔄 **Backpressure Handling** with bounded queues and drop strategies
- 🧵 **Resource-Managed Concurrency** with fixed thread pools
- 🔍 **Comprehensive Filtering** API with multiple query parameters
- 📊 **Real-time Metrics** endpoints for monitoring
- 🛡️ **Blacklist Checking** for security auditing
- 🧪 **Complete Test Coverage** with unit and integration tests

## 🚀 Quick Start

### Prerequisites
- **Java 8** (JDK 1.8)
- **Apache Maven 3.9.8**

### 1. Clone Repository
```bash
git clone https://github.com/yourusername/centralized-logging.git
cd centralized-logging
```

### 2. Build Project
```bash
mvn clean compile
```

### 3. Start Services (4 separate terminals)

**Terminal 1 - Log Server:**
```bash
mvn exec:java -Dexec.mainClass="org.example.server.LogServerMicroservice"
```

**Terminal 2 - Log Collector:**
```bash
mvn exec:java -Dexec.mainClass="org.example.collector.LogCollectorMicroservice"
```

**Terminal 3 - Client 1:**
```bash
mvn exec:java -Dexec.mainClass="org.example.client.ClientMicroservice" -Dexec.args="8081"
```

**Terminal 4 - Client 2:**
```bash
mvn exec:java -Dexec.mainClass="org.example.client.ClientMicroservice" -Dexec.args="8084"
```

### 4. Test the System
```bash
# Get all logs
curl "http://localhost:8083/logs"

# Check metrics
curl "http://localhost:8083/metrics"
```

## 📡 API Endpoints

### Query Logs
| Endpoint | Method | Description | Example |
|----------|--------|-------------|---------|
| `/logs` | GET | Get all logs | `GET /logs` |
| `/logs?service=X` | GET | Filter by service | `GET /logs?service=linux_login` |
| `/logs?level=X` | GET | Filter by severity | `GET /logs?level=ERROR` |
| `/logs?username=X` | GET | Filter by user | `GET /logs?username=root` |
| `/logs?is.blacklisted=X` | GET | Filter blacklisted | `GET /logs?is.blacklisted=true` |

### Log Ingestion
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
# Server metrics
curl "http://localhost:8083/metrics"

# Collector metrics  
curl "http://localhost:8082/metrics"
```

## 🧪 Testing

### Run Tests
```bash
mvn test
```

### Test Coverage
- **Unit Tests**: LogParserTest, LogGeneratorTest
- **Integration Tests**: LogServerIntegrationTest
- **API Testing**: Postman collection included

### Import Postman Collection
1. Open Postman
2. Import: `src/main/resources/postman/Centralized-Logging-APIs.postman_collection.json`
3. Test all endpoints with pre-configured requests

## 🏛️ Architecture Details

### Concurrency Implementation
```java
// Bounded thread pools prevent resource exhaustion
ExecutorService executor = Executors.newFixedThreadPool(8);

// Blocking queue for backpressure handling  
BlockingQueue<String> logQueue = new ArrayBlockingQueue<>(1000);

// Parallel processing with worker threads
for (int i = 0; i < 4; i++) {
    executor.submit(() -> processLogs());
}
```

### Backpressure Handling
- **Bounded Queues**: 1000 log capacity with overflow protection
- **Drop Strategy**: Graceful degradation when capacity exceeded
- **Resource Management**: Fixed thread pools prevent memory exhaustion

### Log Categories
- **Linux**: `login.audit`, `syslog` (kernel, cron, systemd)
- **Windows**: `login.audit`, `event.log` (application events)

## 📊 Performance

- **Throughput**: ~200 logs/minute per client
- **Latency**: <10ms log processing, <50ms API queries
- **Concurrency**: 4 parallel processors with bounded resources
- **Memory**: Efficient with bounded collections

## 🔧 Configuration

### Service Ports
- **Log Server**: 8083 (HTTP REST API)
- **Log Collector**: 8082 (HTTP metrics) + 9999 (UDP listener)
- **Client Services**: 8081, 8084 (configurable)

### Blacklist Configuration
Edit `LogParser.java` to modify blacklisted users/IPs:
```java
BLACKLISTED_USERS.add("malicious_user");
BLACKLISTED_IPS.add("192.168.1.100");
```

## 📚 Documentation

- **[Interview Q&A Guide](INTERVIEW_QA.md)** - Comprehensive technical interview questions
- **[Project Flow](PROJECT_FLOW.md)** - Step-by-step demonstration guide
- **[Project Overview](PROJECT_OVERVIEW.md)** - Architecture and implementation details

## 🐳 Docker Support

### Build and Run
```bash
# Build images
docker-compose build

# Start all services
docker-compose up

# Scale clients
docker-compose up --scale client-1=2 --scale client-2=2
```

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🎯 Use Cases

- **System Monitoring**: Centralized log aggregation for distributed systems
- **Security Auditing**: Track login attempts and user activities
- **Performance Analysis**: Monitor application and system events
- **Compliance**: Maintain audit trails for regulatory requirements

## 🔍 Troubleshooting

### Common Issues
- **Port in use**: Run `./cleanup-and-start.sh` to kill existing processes
- **No logs appearing**: Check UDP connectivity on port 9999
- **Build failures**: Verify Java 8 and Maven 3.9.8 installation

### Debug Commands
```bash
# Check service status
lsof -i :8083  # Log server
lsof -i :8082  # Log collector
lsof -i :9999  # UDP listener

# Monitor in real-time
watch -n 2 'curl -s http://localhost:8083/metrics | jq .totalLogsReceived'
```

## 📞 Support

For questions and support:
- Create an [Issue](https://github.com/yourusername/centralized-logging/issues)
- Check [Documentation](INTERVIEW_QA.md)
- Review [Project Flow](PROJECT_FLOW.md)

---

**Built with ❤️ using Java 8, Spring Boot, and Maven**