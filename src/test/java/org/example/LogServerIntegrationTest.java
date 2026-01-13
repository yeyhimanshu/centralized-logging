package org.example;

import org.example.model.LogEntry;
import org.example.server.LogServerMicroservice;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = LogServerMicroservice.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LogServerIntegrationTest {
    
    @LocalServerPort
    private int port;
    
    private final TestRestTemplate restTemplate = new TestRestTemplate();
    
    @Test
    public void testIngestAndQueryLogs() {
        String baseUrl = "http://localhost:" + port;
        
        // Create test log entry
        LogEntry logEntry = new LogEntry("login.audit", "linux", "testuser", "testhost", "INFO", "test message");
        
        // Test ingestion
        ResponseEntity<String> ingestResponse = restTemplate.postForEntity(
            baseUrl + "/ingest", logEntry, String.class);
        assertEquals(HttpStatus.OK, ingestResponse.getStatusCode());
        
        // Test query
        ResponseEntity<LogEntry[]> queryResponse = restTemplate.getForEntity(
            baseUrl + "/logs?username=testuser", LogEntry[].class);
        assertEquals(HttpStatus.OK, queryResponse.getStatusCode());
        
        LogEntry[] logs = queryResponse.getBody();
        assertNotNull(logs);
        assertTrue(logs.length > 0);
        assertEquals("testuser", logs[0].getUsername());
    }
    
    @Test
    public void testMetricsEndpoint() {
        String baseUrl = "http://localhost:" + port;
        
        ResponseEntity<String> response = restTemplate.getForEntity(
            baseUrl + "/metrics", String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}