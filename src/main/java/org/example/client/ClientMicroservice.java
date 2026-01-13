package org.example.client;

import org.example.util.LogGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

@SpringBootApplication
@EnableScheduling
public class ClientMicroservice {
    
    public static void main(String[] args) {
        System.setProperty("server.port", args.length > 0 ? args[0] : "8081");
        SpringApplication.run(ClientMicroservice.class, args);
    }
}

@Component
class LogSender {
    private final LogGenerator logGenerator = new LogGenerator();
    private final ExecutorService executor = Executors.newFixedThreadPool(5);
    private final String collectorHost = "localhost";
    private final int collectorPort = 9999;
    
    @Scheduled(fixedRate = 1500) // Every 1.5 seconds
    public void sendLog() {
        executor.submit(new Runnable() {
            @Override
            public void run() {
                DatagramSocket socket = null;
                try {
                    socket = new DatagramSocket();
                    String logMessage = generateRandomLog();
                    byte[] buffer = logMessage.getBytes();
                    
                    DatagramPacket packet = new DatagramPacket(
                        buffer, buffer.length, 
                        InetAddress.getByName(collectorHost), 
                        collectorPort
                    );
                    
                    socket.send(packet);
                    System.out.println("Sent: " + logMessage);
                    
                } catch (IOException e) {
                    System.err.println("Failed to send log: " + e.getMessage());
                } finally {
                    if (socket != null) {
                        socket.close();
                    }
                }
            }
        });
    }
    
    private String generateRandomLog() {
        int logType = ThreadLocalRandom.current().nextInt(4);
        switch (logType) {
            case 0: return logGenerator.generateLinuxLoginLog();
            case 1: return logGenerator.generateLinuxSyslog();
            case 2: return logGenerator.generateWindowsLoginLog();
            case 3: return logGenerator.generateWindowsEventLog();
            default: return logGenerator.generateLinuxLoginLog();
        }
    }
}