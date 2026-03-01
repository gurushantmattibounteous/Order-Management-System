package com.oms.ordermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrderManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderManagementApplication.class, args);
        System.out.println("\n Order Management System started!");
        System.out.println("📋 API Endpoints:");
        System.out.println("   POST   http://localhost:8080/api/orders            - Place order");
        System.out.println("   GET    http://localhost:8080/api/orders            - All orders");
        System.out.println("   GET    http://localhost:8080/api/orders/{id}       - Get by ID");
        System.out.println("   GET    http://localhost:8080/api/orders?status=PENDING - Filter by status");
        System.out.println("   PUT    http://localhost:8080/api/orders/{id}/cancel - Cancel order");
        System.out.println("   GET    http://localhost:8080/api/orders/analytics  - Analytics");
        System.out.println("   GET    http://localhost:8080/api/orders/analytics/top?n=5 - Top orders");
        System.out.println("   GET    http://localhost:8080/api/orders/logs       - Audit log\n");
    }
}