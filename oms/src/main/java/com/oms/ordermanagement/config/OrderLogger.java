package com.oms.ordermanagement.config;

import com.oms.ordermanagement.model.Order;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class OrderLogger {

    private static final String LOG_DIR = "order-logs";
    private static final String LOG_FILE = LOG_DIR + "/orders.log";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public OrderLogger() {
        try {
            Files.createDirectories(Paths.get(LOG_DIR));
        } catch (IOException e) {
            System.err.println("[OrderLogger] WARNING: Could not create log directory: " + e.getMessage());
        }
    }

    public synchronized void log(String event, Order order) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String line = String.format("[%s] %s | orderId=%s | customer=%s | symbol=%s | type=%s | status=%s | qty=%.2f | price=%.2f | total=%.2f%n",
                timestamp,
                event,
                order.getOrderId(),
                order.getCustomerId(),
                order.getSymbol(),
                order.getType(),
                order.getStatus(),
                order.getQuantity(),
                order.getPrice(),
                order.getTotalValue()
        );

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            writer.write(line);
            writer.flush();
        } catch (IOException e) {
            System.err.println("[OrderLogger] ERROR writing log: " + e.getMessage());
        }
    }

    public String readAllLogs() {
        Path logPath = Paths.get(LOG_FILE);
        if (!Files.exists(logPath)) {
            return "No log file found. No orders have been processed yet.";
        }

        try {
            return new String(Files.readAllBytes(logPath));
        } catch (IOException e) {
            return "Error reading log file: " + e.getMessage();
        }
    }

    public long countLogEntries() {
        Path logPath = Paths.get(LOG_FILE);
        if (!Files.exists(logPath)) return 0;

        try (var lines = Files.lines(logPath)) {
            return lines.count();
        } catch (IOException e) {
            return 0;
        }
    }
}