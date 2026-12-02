package com.stock.marketdataservice.controller.mcp;

import com.stock.marketdataservice.model.dtos.StockPrice;
import com.stock.marketdataservice.model.entity.Stock;
import com.stock.marketdataservice.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
@RequiredArgsConstructor
public class MarketDataMcpController {
    private final MarketDataService marketDataService;

    @McpTool(description = "Get all stocks with current price")
    public ResponseEntity<List<StockPrice>> getAllStocks(){
        return ResponseEntity.ok(marketDataService.getAllPrices());
    }

    @McpTool(description = "Get current price for specific stock pass arg symbol")
    public ResponseEntity<StockPrice> getCurrentPrice(@McpArg(description = "symbol") String symbol){
        return ResponseEntity.ok(marketDataService.getPrice(symbol.toUpperCase()));
    }

    @McpTool(description = "Return List of stock")
    public ResponseEntity<List<Stock>> getStockList(){
        return ResponseEntity.ok(marketDataService.getStockList());
    }
}
