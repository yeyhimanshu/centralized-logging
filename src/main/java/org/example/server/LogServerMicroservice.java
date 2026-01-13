package org.example.server;

import org.example.model.LogEntry;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@SpringBootApplication
public class LogServerMicroservice {
    
    public static void main(String[] args) {
        System.setProperty("server.port", "8083");
        SpringApplication.run(LogServerMicroservice.class, args);
    }
}

@RestController
class LogServerController {
    private final List<LogEntry> logStorage = new CopyOnWriteArrayList<>();
    private final AtomicLong totalLogsReceived = new AtomicLong(0);
    private final ConcurrentHashMap<String, AtomicLong> categoryMetrics = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> severityMetrics = new ConcurrentHashMap<>();
    
    @PostMapping("/ingest")
    public Map<String, String> ingestLog(@RequestBody LogEntry logEntry) {
        logStorage.add(logEntry);
        totalLogsReceived.incrementAndGet();
        
        // Update metrics
        categoryMetrics.computeIfAbsent(logEntry.getEventCategory(), k -> new AtomicLong(0)).incrementAndGet();
        severityMetrics.computeIfAbsent(logEntry.getSeverity(), k -> new AtomicLong(0)).incrementAndGet();
        
        System.out.println("Ingested log: " + logEntry.getEventCategory() + " from " + logEntry.getHostname());
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        return response;
    }
    
    @GetMapping("/logs")
    public List<LogEntry> queryLogs(
            @RequestParam(required = false) String service,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String username,
            @RequestParam(name = "is.blacklisted", required = false) Boolean isBlacklisted,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(defaultValue = "timestamp") String sort) {
        
        return logStorage.stream()
            .filter(log -> service == null || matchesService(log, service))
            .filter(log -> level == null || log.getSeverity().equalsIgnoreCase(level))
            .filter(log -> username == null || log.getUsername().equals(username))
            .filter(log -> isBlacklisted == null || log.isBlacklisted() == isBlacklisted)
            .sorted((a, b) -> {
                if ("timestamp".equals(sort)) {
                    return b.getTimestamp().compareTo(a.getTimestamp()); // Newest first
                }
                return 0;
            })
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    private boolean matchesService(LogEntry log, String service) {
        String category = log.getEventCategory();
        String sourceType = log.getEventSourceType();
        
        switch (service.toLowerCase()) {
            case "windows_logout":
                return "logout.audit".equals(category) && "windows".equals(sourceType);
            case "linux_login":
                return "login.audit".equals(category) && "linux".equals(sourceType);
            case "windows_login":
                return "login.audit".equals(category) && "windows".equals(sourceType);
            case "linux_syslog":
                return "syslog".equals(category) && "linux".equals(sourceType);
            default:
                return category.contains(service) || sourceType.contains(service);
        }
    }
    
    @GetMapping("/metrics")
    public ServerMetrics getMetrics() {
        return new ServerMetrics(
            totalLogsReceived.get(),
            categoryMetrics,
            severityMetrics
        );
    }
}

class ServerMetrics {
    private final long totalLogsReceived;
    private final ConcurrentHashMap<String, AtomicLong> categoryMetrics;
    private final ConcurrentHashMap<String, AtomicLong> severityMetrics;
    
    public ServerMetrics(long totalLogsReceived, 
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