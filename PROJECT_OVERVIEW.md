# Project Structure

```
centralized-logging/
├── src/
│   ├── main/java/org/example/
│   │   ├── model/
│   │   │   └── LogEntry.java              # Data model for log entries
│   │   ├── util/
│   │   │   ├── LogGenerator.java          # Generates realistic log messages
│   │   │   └── LogParser.java             # Parses and enriches logs
│   │   ├── client/
│   │   │   └── ClientMicroservice.java    # Client service that sends logs
│   │   ├── collector/
│   │   │   └── LogCollectorMicroservice.java # Collector with reactive streams
│   │   ├── server/
│   │   │   └── LogServerMicroservice.java # Central logging server with API
│   │   └── standalone/
│   │       └── StandaloneLogCollector.java # Non-Spring Boot version
│   └── test/java/org/example/
│       ├── LogParserTest.java             # Unit tests for log parsing
│       ├── LogGeneratorTest.java          # Unit tests for log generation
│       └── LogServerIntegrationTest.java  # Integration tests for API
├── pom.xml                                # Maven dependencies
├── README.md                              # Complete documentation
├── start-services.sh                      # Script to start all services
├── compile.sh                             # Manual compilation script
├── Dockerfile                             # Docker container setup
└── docker-compose.yml                     # Multi-service Docker setup
```

## Key Features Implemented

### 1. Event-Driven Architecture (35%)
- **Reactive Streams**: Log Collector uses Spring WebFlux with Flux and Sinks
- **Parallel Processing**: Logs processed in parallel streams with `.parallel(4)`
- **Non-blocking I/O**: UDP listener runs on separate thread, processing is async
- **Event-driven Flow**: Client → UDP → Collector → HTTP → Server

### 2. Backpressure Handling (25%)
- **Bounded Queues**: ArrayBlockingQueue with 1000 capacity in standalone version
- **Drop Strategy**: `onBackpressureDrop()` in reactive streams
- **Queue Limits**: Collector drops logs when processing capacity exceeded
- **Resource Management**: Fixed thread pools prevent unbounded resource usage

### 3. Concurrency & Resource Management
- **Bounded Thread Pools**: `Executors.newFixedThreadPool(5)` in clients
- **Worker Pools**: 4 parallel processors in collector
- **Connection Management**: Proper socket cleanup with try-with-resources
- **Graceful Shutdown**: Shutdown hooks for clean resource cleanup

### 4. API Design & Documentation (10%)
- **RESTful Endpoints**: GET /logs with comprehensive filtering
- **Metrics Endpoints**: /metrics on all services
- **JSON API**: Structured request/response format
- **Query Parameters**: service, level, username, is.blacklisted, limit, sort

### 5. Testing & Code Quality (15%)
- **Unit Tests**: LogParserTest, LogGeneratorTest
- **Integration Tests**: LogServerIntegrationTest
- **Test Coverage**: Core parsing and API functionality
- **Clean Code**: Modular design with separation of concerns

## Running the System

1. **With Maven** (if available):
   ```bash
   ./start-services.sh
   ```

2. **With IDE**: Import as Maven project in Eclipse/IntelliJ

3. **With Docker**:
   ```bash
   docker-compose up --build
   ```

4. **Manual Compilation**:
   ```bash
   ./compile.sh
   ```

The system demonstrates enterprise-grade microservices architecture with proper concurrency handling, backpressure management, and comprehensive API design.