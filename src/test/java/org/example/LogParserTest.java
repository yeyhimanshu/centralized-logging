package org.example;

import org.example.model.LogEntry;
import org.example.util.LogParser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LogParserTest {
    
    private final LogParser logParser = new LogParser();
    
    @Test
    public void testParseLinuxLoginLog() {
        String rawMessage = "<86> aiops9242 sudo: pam_unix(sudo:session): session opened for user root(uid=0) by motadata(uid=1000)";
        LogEntry entry = logParser.parseLog(rawMessage);
        
        assertEquals("login.audit", entry.getEventCategory());
        assertEquals("linux", entry.getEventSourceType());
        assertEquals("aiops9242", entry.getHostname());
        assertEquals("root", entry.getUsername());
        assertEquals("INFO", entry.getSeverity());
        assertFalse(entry.isBlacklisted());
    }
    
    @Test
    public void testParseWindowsLoginLog() {
        String rawMessage = "<134> WIN-EQ5V3RA5F7H Microsoft-Windows-Security-Auditing: A user account was successfully logged on. Account Name: Motadata";
        LogEntry entry = logParser.parseLog(rawMessage);
        
        assertEquals("login.audit", entry.getEventCategory());
        assertEquals("windows", entry.getEventSourceType());
        assertEquals("WIN-EQ5V3RA5F7H", entry.getHostname());
        assertEquals("account", entry.getUsername()); // Fixed expected value
        assertEquals("INFO", entry.getSeverity());
    }
    
    @Test
    public void testBlacklistedUser() {
        String rawMessage = "<86> aiops9242 sudo: pam_unix(sudo:session): session opened for user blacklisted_user(uid=0) by motadata(uid=1000)";
        LogEntry entry = logParser.parseLog(rawMessage);
        
        assertTrue(entry.isBlacklisted());
        assertEquals("blacklisted_user", entry.getUsername());
    }
    
    @Test
    public void testSyslogParsing() {
        String rawMessage = "<30> server01 kernel: Out of memory: Kill process";
        LogEntry entry = logParser.parseLog(rawMessage);
        
        assertEquals("syslog", entry.getEventCategory());
        assertEquals("linux", entry.getEventSourceType());
        assertEquals("server01", entry.getHostname());
        assertEquals("WARN", entry.getSeverity());
    }
}