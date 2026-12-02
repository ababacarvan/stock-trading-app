package com.stock.orderservice.model.dtos;

import com.stock.orderservice.model.enums.OrderStatus;
import com.stock.orderservice.model.enums.OrderType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponse {
    private String id;
    private String userId;
    private String symbol;
    private OrderType type;
    private OrderStatus status;
    private int quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime executedAt;
}
