package com.oms.ordermanagement.controller;

import com.oms.ordermanagement.analytics.AnalyticsService;
import com.oms.ordermanagement.config.OrderLogger;
import com.oms.ordermanagement.service.OrderService;
import com.oms.ordermanagement.dto.AnalyticsResponse;
import com.oms.ordermanagement.dto.CreateOrderRequest;
import com.oms.ordermanagement.dto.OrderResponse;
import com.oms.ordermanagement.model.OrderStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AnalyticsService analyticsService;
    private final OrderLogger orderLogger;

    public OrderController(OrderService orderService,
                           AnalyticsService analyticsService,
                           OrderLogger orderLogger) {
        this.orderService = orderService;
        this.analyticsService = analyticsService;
        this.orderLogger = orderLogger;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.placeOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String customerId) {

        if (status != null) {
            return ResponseEntity.ok(orderService.getOrdersByStatus(status));
        }
        if (customerId != null) {
            return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
        }
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrder(orderId));
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId));
    }

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(analyticsService.computeAnalytics());
    }

    @GetMapping("/analytics/top")
    public ResponseEntity<List<OrderResponse>> getTopOrders(
            @RequestParam(defaultValue = "5") int n) {
        return ResponseEntity.ok(
                analyticsService.getTopOrdersByValue(n).stream()
                        .map(OrderResponse::from)
                        .toList()
        );
    }

    @GetMapping("/logs")
    public ResponseEntity<Map<String, Object>> getLogs() {
        return ResponseEntity.ok(Map.of(
                "totalEntries", orderLogger.countLogEntries(),
                "log", orderLogger.readAllLogs()
        ));
    }
}