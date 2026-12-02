package com.stock.portfolioservice.apenFeign;

import com.stock.portfolioservice.model.dtos.StockPrice;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "market-data-service", path = "/api/markets")
public interface MarketDataClient {
    @GetMapping("/stocks/{symbol}")
    StockPrice getCurrentPrice(@PathVariable String symbol);
}
