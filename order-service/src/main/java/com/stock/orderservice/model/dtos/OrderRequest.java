package com.stock.orderservice.model.dtos;

import com.stock.orderservice.model.enums.OrderStatus;
import com.stock.orderservice.model.enums.OrderType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderRequest {
    private String userId;
    private String symbol;
    private OrderType type;
    private int quantity;
}
