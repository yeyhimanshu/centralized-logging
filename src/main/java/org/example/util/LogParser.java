package org.example.util;

import org.example.model.LogEntry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Set;
import java.util.HashSet;

public class LogParser {
    private static final Pattern PRIORITY_PATTERN = Pattern.compile("<(\\d+)>");
    private static final Pattern HOSTNAME_PATTERN = Pattern.compile("<\\d+>\\s+(\\S+)");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("(?:user\\s+(\\w+)|Account Name:\\s+(\\w+)|by\\s+(\\w+)\\(uid=\\d+\\))");
    
    private static final Set<String> BLACKLISTED_USERS = new HashSet<>();
    private static final Set<String> BLACKLISTED_IPS = new HashSet<>();
    
    static {
        BLACKLISTED_USERS.add("blacklisted_user");
        BLACKLISTED_USERS.add("malicious");
        BLACKLISTED_IPS.add("192.168.1.100");
        BLACKLISTED_IPS.add("10.0.0.50");
    }
    
    public LogEntry parseLog(String rawMessage) {
        String eventCategory = determineEventCategory(rawMessage);
        String eventSourceType = determineSourceType(rawMessage);
        String hostname = extractHostname(rawMessage);
        String username = extractUsername(rawMessage);
        String severity = determineSeverity(rawMessage);
        
        LogEntry entry = new LogEntry(eventCategory, eventSourceType, username, hostname, severity, rawMessage);
        entry.setBlacklisted(isBlacklisted(username, null));
        
        return entry;
    }
    
    private String determineEventCategory(String message) {
        if (message.contains("session opened") || message.contains("logged on")) {
            return "login.audit";
        } else if (message.contains("session closed") || message.contains("logged off")) {
            return "logout.audit";
        } else if (message.contains("kernel") || message.contains("cron") || message.contains("systemd")) {
            return "syslog";
        } else if (message.contains("Application Error") || message.contains("System Event")) {
            return "event.log";
        }
        return "unknown";
    }
    
    private String determineSourceType(String message) {
        if (message.contains("WIN-") || message.contains("Microsoft-Windows")) {
            return "windows";
        }
        return "linux";
    }
    
    private String extractHostname(String message) {
        Matcher matcher = HOSTNAME_PATTERN.matcher(message);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "unknown";
    }
    
    private String extractUsername(String message) {
        Matcher matcher = USERNAME_PATTERN.matcher(message);
        if (matcher.find()) {
            for (int i = 1; i <= matcher.groupCount(); i++) {
                if (matcher.group(i) != null) {
                    return matcher.group(i);
                }
            }
        }
        return "unknown";
    }
    
    private String determineSeverity(String message) {
        if (message.contains("Error") || message.contains("failed")) {
            return "ERROR";
        } else if (message.contains("Warning") || message.contains("Kill process")) {
            return "WARN";
        } else if (message.contains("DEBUG")) {
            return "DEBUG";
        }
        return "INFO";
    }
    
    private boolean isBlacklisted(String username, String ip) {
        return BLACKLISTED_USERS.contains(username) || BLACKLISTED_IPS.contains(ip);
    }
}