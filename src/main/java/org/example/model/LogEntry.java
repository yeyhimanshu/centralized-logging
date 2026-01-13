package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public class LogEntry {
    private String timestamp;
    @JsonProperty("event.category")
    private String eventCategory;
    @JsonProperty("event.source.type")
    private String eventSourceType;
    private String username;
    private String hostname;
    private String severity;
    @JsonProperty("raw.message")
    private String rawMessage;
    @JsonProperty("is.blacklisted")
    private boolean isBlacklisted;

    public LogEntry() {}

    public LogEntry(String eventCategory, String eventSourceType, String username, 
                   String hostname, String severity, String rawMessage) {
        this.timestamp = Instant.now().toString();
        this.eventCategory = eventCategory;
        this.eventSourceType = eventSourceType;
        this.username = username;
        this.hostname = hostname;
        this.severity = severity;
        this.rawMessage = rawMessage;
        this.isBlacklisted = false;
    }

    // Getters and setters
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    
    public String getEventCategory() { return eventCategory; }
    public void setEventCategory(String eventCategory) { this.eventCategory = eventCategory; }
    
    public String getEventSourceType() { return eventSourceType; }
    public void setEventSourceType(String eventSourceType) { this.eventSourceType = eventSourceType; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getHostname() { return hostname; }
    public void setHostname(String hostname) { this.hostname = hostname; }
    
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    
    public String getRawMessage() { return rawMessage; }
    public void setRawMessage(String rawMessage) { this.rawMessage = rawMessage; }
    
    public boolean isBlacklisted() { return isBlacklisted; }
    public void setBlacklisted(boolean blacklisted) { isBlacklisted = blacklisted; }
}