#!/bin/bash

echo "=== Centralized Logging System Startup ==="

# Kill any existing processes on our ports
echo "1. Cleaning up existing processes..."
pkill -f "LogServerMicroservice" 2>/dev/null
pkill -f "LogCollectorMicroservice" 2>/dev/null  
pkill -f "ClientMicroservice" 2>/dev/null

# Wait for processes to terminate
sleep 2

# Check if ports are free
echo "2. Checking port availability..."
if lsof -ti:8083 >/dev/null 2>&1; then
    echo "Port 8083 still in use, killing process..."
    kill -9 $(lsof -ti:8083) 2>/dev/null
fi

if lsof -ti:8082 >/dev/null 2>&1; then
    echo "Port 8082 still in use, killing process..."
    kill -9 $(lsof -ti:8082) 2>/dev/null
fi

if lsof -ti:9999 >/dev/null 2>&1; then
    echo "Port 9999 still in use, killing process..."
    kill -9 $(lsof -ti:9999) 2>/dev/null
fi

sleep 1

echo "3. All ports cleared!"
echo ""
echo "4. Now start services in separate terminals:"
echo ""
echo "Terminal 1 - Log Server (Port 8083):"
echo "mvn exec:java -Dexec.mainClass=\"org.example.server.LogServerMicroservice\""
echo ""
echo "Terminal 2 - Log Collector (Port 8082 + UDP 9999):"
echo "mvn exec:java -Dexec.mainClass=\"org.example.collector.LogCollectorMicroservice\""
echo ""
echo "Terminal 3 - Client 1 (Port 8081):"
echo "mvn exec:java -Dexec.mainClass=\"org.example.client.ClientMicroservice\" -Dexec.args=\"8081\""
echo ""
echo "Terminal 4 - Client 2 (Port 8084):"
echo "mvn exec:java -Dexec.mainClass=\"org.example.client.ClientMicroservice\" -Dexec.args=\"8084\""
echo ""
echo "5. Test with:"
echo "curl 'http://localhost:8083/logs'"