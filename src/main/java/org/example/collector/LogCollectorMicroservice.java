package org.example.collector;

import org.example.model.LogEntry;
import org.example.util.LogParser;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

@SpringBootApplication
public class LogCollectorMicroservice {
    
    public static void main(String[] args) {
        System.setProperty("server.port", "8082");
        SpringApplication.run(LogCollectorMicroservice.class, args);
    }
}

@Component
class LogCollector {
    private final LogParser logParser = new LogParser();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExecutorService executor = Executors.newFixedThreadPool(8);
    private final BlockingQueue<String> logQueue = new ArrayBlockingQueue<String>(1000);
    private final AtomicLong totalLogsReceived = new AtomicLong(0);
    private final ConcurrentHashMap<String, AtomicLong> categoryMetrics = new ConcurrentHashMap<String, AtomicLong>();
    private final ConcurrentHashMap<String, AtomicLong> severityMetrics = new ConcurrentHashMap<String, AtomicLong>();
    private volatile boolean running = true;
    
    @EventListener(ApplicationReadyEvent.class)
    public void startLogCollection() {
        // Start UDP listener
        executor.submit(new Runnable() {
            @Override
            public void run() {
                listenForLogs();
            }
        });
        
        // Start log processors
        for (int i = 0; i < 4; i++) {
            executor.submit(new Runnable() {
                @Override
                public void run() {
                    processLogs();
                }
            });
        }
    }
    
    private void listenForLogs() {
        DatagramSocket socket = null;
        try {
            socket = new DatagramSocket(9999);
            System.out.println("Log Collector listening on port 9999");
            byte[] buffer = new byte[1024];
            
            while (running) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                String message = new String(packet.getData(), 0, packet.getLength());
                totalLogsReceived.incrementAndGet();
                
                // Add to queue with backpressure handling
                if (!logQueue.offer(message)) {
                    System.err.println("Queue full, dropping log: " + message);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in log collection: " + e.getMessage());
        } finally {
            if (socket != null) {
                socket.close();
            }
        }
    }
    
    private void processLogs() {
        while (running) {
            try {
                String rawMessage = logQueue.take();
                LogEntry logEntry = parseAndEnrichLog(rawMessage);
                if (logEntry != null) {
                    forwardToLogServer(logEntry);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
    
    private LogEntry parseAndEnrichLog(String rawMessage) {
        try {
            // Extract JSON message
            String actualMessage = objectMapper.readTree(rawMessage).get("message").asText();
            
            LogEntry logEntry = logParser.parseLog(actualMessage);
            
            // Update metrics
            String category = logEntry.getEventCategory();
            if (!categoryMetrics.containsKey(category)) {
                categoryMetrics.put(category, new AtomicLong(0));
            }
            categoryMetrics.get(category).incrementAndGet();
            
            String severity = logEntry.getSeverity();
            if (!severityMetrics.containsKey(severity)) {
                severityMetrics.put(severity, new AtomicLong(0));
            }
            severityMetrics.get(severity).incrementAndGet();
            
            return logEntry;
        } catch (Exception e) {
            System.err.println("Error parsing log: " + e.getMessage());
            return null;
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
            
            OutputStream os = conn.getOutputStream();
            os.write(jsonPayload.getBytes());
            os.close();
            
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                System.out.println("Forwarded log successfully");
            } else {
                System.err.println("Failed to forward log, response code: " + responseCode);
            }
            
        } catch (Exception e) {
            System.err.println("Failed to forward log: " + e.getMessage());
        }
    }
    
    public AtomicLong getTotalLogsReceived() { return totalLogsReceived; }
    public ConcurrentHashMap<String, AtomicLong> getCategoryMetrics() { return categoryMetrics; }
    public ConcurrentHashMap<String, AtomicLong> getSeverityMetrics() { return severityMetrics; }
}

@RestController
class CollectorMetricsController {
    private final LogCollector logCollector;
    
    public CollectorMetricsController(LogCollector logCollector) {
        this.logCollector = logCollector;
    }
    
    @GetMapping("/metrics")
    public CollectorMetrics getMetrics() {
        return new CollectorMetrics(
            logCollector.getTotalLogsReceived().get(),
            logCollector.getCategoryMetrics(),
            logCollector.getSeverityMetrics()
        );
    }
}

class CollectorMetrics {
    private final long totalLogsReceived;
    private final ConcurrentHashMap<String, AtomicLong> categoryMetrics;
    private final ConcurrentHashMap<String, AtomicLong> severityMetrics;
    
    public CollectorMetrics(long totalLogsReceived, 
                          ConcurrentHashMap<String, AtomicLong> categoryMetrics,
                          ConcurrentHashMap<String, AtomicLong> severityMetrics) {
        this.totalLogsReceived = totalLogsReceived;
        this.categoryMetrics = categoryMetrics;
        this.severityMetrics = severityMetrics;
    }
    
    public long getTotalLogsReceived() { return totalLogsReceived; }
    public ConcurrentHashMap<String, AtomicLong> getCategoryMetrics() { return categoryMetrics; }
    public ConcurrentHashMap<String, AtomicLong> getSeverityMetrics() { return severityMetrics; }
}