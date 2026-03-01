package com.oms.ordermanagement.analytics;

import com.oms.ordermanagement.dao.OrderDao;
import com.oms.ordermanagement.dto.AnalyticsResponse;
import com.oms.ordermanagement.model.Order;
import com.oms.ordermanagement.model.OrderType;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final OrderDao orderDao;

    public AnalyticsService(OrderDao orderDao) {
        this.orderDao = orderDao;
    }

    public AnalyticsResponse computeAnalytics() {
        List<Order> allOrders = orderDao.findAll();

        return AnalyticsResponse.builder()
                .totalOrderCount(allOrders.size())
                .totalOrderAmount(computeTotalAmount(allOrders))
                .totalBuyAmount(computeAmountByType(allOrders, OrderType.BUY))
                .totalSellAmount(computeAmountByType(allOrders, OrderType.SELL))
                .topCustomerByVolume(findTopCustomer(allOrders))
                .topCustomerVolume(findTopCustomerVolume(allOrders))
                .ordersByStatus(groupByStatus(allOrders))
                .build();
    }

    public double computeTotalAmount(List<Order> orders) {
        return orders.stream()
                .mapToDouble(Order::getTotalValue)
                .sum();
    }

    public double computeAmountByType(List<Order> orders, OrderType type) {
        return orders.stream()
                .filter(order -> order.getType() == type)
                .mapToDouble(Order::getTotalValue)
                .sum();
    }

    public String findTopCustomer(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getCustomerId,
                        Collectors.summingDouble(Order::getTotalValue)
                ))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("No orders yet");
    }

    public double findTopCustomerVolume(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getCustomerId,
                        Collectors.summingDouble(Order::getTotalValue)
                ))
                .values().stream()
                .max(Double::compareTo)
                .orElse(0.0);
    }

    public Map<String, Long> groupByStatus(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getStatus().name(),
                        Collectors.counting()
                ));
    }

    public List<Order> getTopOrdersByValue(int n) {
        return orderDao.findAll().stream()
                .sorted(Comparator.comparingDouble(Order::getTotalValue).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }
}