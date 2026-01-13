#!/bin/bash

# Centralized Logging System Startup Script

echo "Starting Centralized Logging System..."

# Build the project
echo "Building project..."
mvn clean compile -q

# Start Log Server
echo "Starting Log Server on port 8083..."
mvn exec:java -Dexec.mainClass="org.example.server.LogServerMicroservice" -q &
LOG_SERVER_PID=$!
sleep 3

# Start Log Collector
echo "Starting Log Collector on port 8082..."
mvn exec:java -Dexec.mainClass="org.example.collector.LogCollectorMicroservice" -q &
COLLECTOR_PID=$!
sleep 3

# Start Client Services
echo "Starting Client Service 1 on port 8081..."
mvn exec:java -Dexec.mainClass="org.example.client.ClientMicroservice" -Dexec.args="8081" -q &
CLIENT1_PID=$!

echo "Starting Client Service 2 on port 8084..."
mvn exec:java -Dexec.mainClass="org.example.client.ClientMicroservice" -Dexec.args="8084" -q &
CLIENT2_PID=$!

echo ""
echo "All services started successfully!"
echo "Log Server: http://localhost:8083"
echo "Log Collector: http://localhost:8082"
echo "Client 1: http://localhost:8081"
echo "Client 2: http://localhost:8084"
echo ""
echo "Try these API calls:"
echo "curl 'http://localhost:8083/logs'"
echo "curl 'http://localhost:8083/metrics'"
echo "curl 'http://localhost:8082/metrics'"
echo ""
echo "Press Ctrl+C to stop all services"

# Trap Ctrl+C and kill all processes
trap 'echo "Stopping all services..."; kill $LOG_SERVER_PID $COLLECTOR_PID $CLIENT1_PID $CLIENT2_PID 2>/dev/null; exit' INT

# Wait for all processes
wait