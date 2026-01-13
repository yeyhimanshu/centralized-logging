#!/bin/bash

# Java 8 Compatible Centralized Logging System

echo "=== Centralized Logging System - Java 8 ==="
echo "Prerequisites: Java 8, Maven 3.9.8"
echo ""

# Build
echo "1. Building project..."
mvn clean compile -q

if [ $? -ne 0 ]; then
    echo "Build failed! Check Java 8 and Maven 3.9.8 are installed."
    exit 1
fi

echo "2. Build successful!"
echo ""
echo "3. Start services in separate terminals:"
echo ""
echo "Terminal 1 - Log Server:"
echo "mvn exec:java -Dexec.mainClass=\"org.example.server.LogServerMicroservice\""
echo ""
echo "Terminal 2 - Log Collector:"
echo "mvn exec:java -Dexec.mainClass=\"org.example.collector.LogCollectorMicroservice\""
echo ""
echo "Terminal 3 - Client 1:"
echo "mvn exec:java -Dexec.mainClass=\"org.example.client.ClientMicroservice\" -Dexec.args=\"8081\""
echo ""
echo "Terminal 4 - Client 2:"
echo "mvn exec:java -Dexec.mainClass=\"org.example.client.ClientMicroservice\" -Dexec.args=\"8084\""
echo ""
echo "4. Test APIs:"
echo "curl 'http://localhost:8083/logs'"
echo "curl 'http://localhost:8083/metrics'"
echo ""
echo "Services will be available at:"
echo "- Log Server: http://localhost:8083"
echo "- Log Collector: http://localhost:8082"
echo "- Client 1: http://localhost:8081"
echo "- Client 2: http://localhost:8084"