package com.oms.ordermanagement.dto;

import com.oms.ordermanagement.model.OrderType;
import lombok.Data;

@Data
public class CreateOrderRequest {

    private String customerId;
    private String symbol;
    private OrderType type;
    private double quantity;
    private double price;
}