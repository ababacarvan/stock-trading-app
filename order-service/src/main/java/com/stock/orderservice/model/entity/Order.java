package com.stock.orderservice.model.entity;

import com.stock.orderservice.model.enums.OrderStatus;
import com.stock.orderservice.model.enums.OrderType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String userId;
    private String symbol;
    @Enumerated(EnumType.STRING)
    private OrderType type;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private int quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime executedAt;
}
