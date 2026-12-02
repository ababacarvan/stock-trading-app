package com.stock.marketdataservice.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class Stock {
    @Id
    @Column(nullable = false, unique = true)
    private String symbol;
    private String companyName;
    private BigDecimal initialPrice;
    private String exchange;
    private String currency;
    private boolean active;

}
