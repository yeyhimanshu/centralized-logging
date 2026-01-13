package org.example.util;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class LogGenerator {
    private static final String[] LINUX_HOSTNAMES = {"aiops9242", "server01", "web-server", "db-server"};
    private static final String[] WINDOWS_HOSTNAMES = {"WIN-EQ5V3RA5F7H", "WIN-SERVER01", "WIN-WEB01"};
    private static final String[] USERNAMES = {"root", "admin", "motadata", "user1", "service", "blacklisted_user"};
    private static final String[] SEVERITIES = {"INFO", "WARN", "ERROR", "DEBUG"};
    
    private final Random random = ThreadLocalRandom.current();
    
    public String generateLinuxLoginLog() {
        String hostname = LINUX_HOSTNAMES[random.nextInt(LINUX_HOSTNAMES.length)];
        String username = USERNAMES[random.nextInt(USERNAMES.length)];
        int priority = 86;
        
        return String.format("{\"message\": \"<%d> %s sudo: pam_unix(sudo:session): session opened for user %s(uid=0) by motadata(uid=1000)\"}", 
                           priority, hostname, username);
    }
    
    public String generateLinuxSyslog() {
        String hostname = LINUX_HOSTNAMES[random.nextInt(LINUX_HOSTNAMES.length)];
        int priority = 30;
        String[] syslogMessages = {
            "kernel: Out of memory: Kill process",
            "cron[1234]: (root) CMD (/usr/bin/updatedb)",
            "systemd[1]: Started Daily apt download activities"
        };
        
        return String.format("{\"message\": \"<%d> %s %s\"}", 
                           priority, hostname, syslogMessages[random.nextInt(syslogMessages.length)]);
    }
    
    public String generateWindowsLoginLog() {
        String hostname = WINDOWS_HOSTNAMES[random.nextInt(WINDOWS_HOSTNAMES.length)];
        String username = USERNAMES[random.nextInt(USERNAMES.length)];
        int priority = 134;
        
        return String.format("{\"message\": \"<%d> %s Microsoft-Windows-Security-Auditing: A user account was successfully logged on. Account Name: %s\"}", 
                           priority, hostname, username);
    }
    
    public String generateWindowsEventLog() {
        String hostname = WINDOWS_HOSTNAMES[random.nextInt(WINDOWS_HOSTNAMES.length)];
        int priority = 134;
        String[] eventMessages = {
            "Application Error: The application failed to initialize properly",
            "System Event: The system has been shut down unexpectedly",
            "Service Control Manager: The Windows Update service entered the running state"
        };
        
        return String.format("{\"message\": \"<%d> %s %s\"}", 
                           priority, hostname, eventMessages[random.nextInt(eventMessages.length)]);
    }
    
    public String getRandomSeverity() {
        return SEVERITIES[random.nextInt(SEVERITIES.length)];
    }
}