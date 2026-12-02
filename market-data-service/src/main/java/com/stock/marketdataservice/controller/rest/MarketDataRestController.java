package com.stock.marketdataservice.controller.rest;

import com.stock.marketdataservice.model.dtos.StockPrice;
import com.stock.marketdataservice.model.entity.Stock;
import com.stock.marketdataservice.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/api/markets")
@RequiredArgsConstructor
@Slf4j
public class MarketDataRestController {
    private final MarketDataService marketDataService;

    /**
     * Get all stocks with current price
     *
     */
    @GetMapping("/stocks")
    public ResponseEntity<List<StockPrice>> getAllStocks(){
        return ResponseEntity.ok(marketDataService.getAllPrices());
    }
    /**
     * Get current price for specific stock
     */
    @GetMapping("/stocks/{symbol}")
    public ResponseEntity<StockPrice> getCurrentPrice(@PathVariable String symbol){
        return ResponseEntity.ok(marketDataService.getPrice(symbol.toUpperCase()));
    }
    /**
     * List of stock
     */
    @GetMapping("/stocks/list")
    public ResponseEntity<List<Stock>> getStockList(){
        return ResponseEntity.ok(marketDataService.getStockList());
    }
}
