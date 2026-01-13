package org.example.standalone;

import org.example.model.LogEntry;
import org.example.util.LogParser;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Standalone version of the log collector that doesn't require Spring Boot
 */
public class StandaloneLogCollector {
    private final LogParser logParser = new LogParser();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExecutorService executor = Executors.newFixedThreadPool(10);
    private final BlockingQueue<String> logQueue = new ArrayBlockingQueue<>(1000);
    private volatile boolean running = true;
    
    public static void main(String[] args) {
        new StandaloneLogCollector().start();
    }
    
    public void start() {
        System.out.println("Starting Standalone Log Collector on port 9999");
        
        // Start UDP listener
        executor.submit(this::listenForLogs);
        
        // Start log processors
        for (int i = 0; i < 4; i++) {
            executor.submit(this::processLogs);
        }
        
        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            running = false;
            executor.shutdown();
        }));
        
        // Keep main thread alive
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private void listenForLogs() {
        try (DatagramSocket socket = new DatagramSocket(9999)) {
            byte[] buffer = new byte[1024];
            
            while (running) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                String message = new String(packet.getData(), 0, packet.getLength());
                
                // Add to queue with backpressure handling
                if (!logQueue.offer(message)) {
                    System.err.println("Queue full, dropping log: " + message);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in UDP listener: " + e.getMessage());
        }
    }
    
    private void processLogs() {
        while (running) {
            try {
                String rawMessage = logQueue.poll(1, TimeUnit.SECONDS);
                if (rawMessage != null) {
                    processLog(rawMessage);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
    
    private void processLog(String rawMessage) {
        try {
            // Extract JSON message
            String actualMessage = objectMapper.readTree(rawMessage).get("message").asText();
            
            // Parse and enrich
            LogEntry logEntry = logParser.parseLog(actualMessage);
            
            // Forward to log server (simplified HTTP POST)
            forwardToLogServer(logEntry);
            
            System.out.println("Processed: " + logEntry.getEventCategory() + " from " + logEntry.getHostname());
            
        } catch (Exception e) {
            System.err.println("Error processing log: " + e.getMessage());
        }
    }
    
    private void forwardToLogServer(LogEntry logEntry) {
        try {
            URL url = new URL("http://localhost:8083/ingest");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            String jsonPayload = objectMapper.writeValueAsString(logEntry);
            
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonPayload.getBytes());
            }
            
            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                System.err.println("Failed to forward log, response code: " + responseCode);
            }
            
        } catch (Exception e) {
            System.err.println("Error forwarding log: " + e.getMessage());
        }
    }
}