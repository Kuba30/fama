package com.example.fama.models.dto;

import com.example.fama.models.entities.OrderItem;
import lombok.Data;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrderDto implements Serializable {
    private Long id;
    private Long userId;
    private String userName;
    private String status;
    private BigDecimal totalPrice;
    private String shippingAddress;
    private Instant createdAt;
    private List<OrderItemDto> orderItems;
}