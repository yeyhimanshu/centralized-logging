package org.example;

import org.example.util.LogGenerator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LogGeneratorTest {
    
    private final LogGenerator logGenerator = new LogGenerator();
    
    @Test
    public void testGenerateLinuxLoginLog() {
        String log = logGenerator.generateLinuxLoginLog();
        assertNotNull(log);
        assertTrue(log.contains("\"message\""));
        assertTrue(log.contains("session opened"));
    }
    
    @Test
    public void testGenerateLinuxSyslog() {
        String log = logGenerator.generateLinuxSyslog();
        assertNotNull(log);
        assertTrue(log.contains("\"message\""));
    }
    
    @Test
    public void testGenerateWindowsLoginLog() {
        String log = logGenerator.generateWindowsLoginLog();
        assertNotNull(log);
        assertTrue(log.contains("\"message\""));
        assertTrue(log.contains("Microsoft-Windows-Security-Auditing"));
    }
    
    @Test
    public void testGenerateWindowsEventLog() {
        String log = logGenerator.generateWindowsEventLog();
        assertNotNull(log);
        assertTrue(log.contains("\"message\""));
    }
    
    @Test
    public void testGetRandomSeverity() {
        String severity = logGenerator.getRandomSeverity();
        assertNotNull(severity);
        assertTrue(severity.matches("INFO|WARN|ERROR|DEBUG"));
    }
}