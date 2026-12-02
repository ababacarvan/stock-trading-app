package com.stock.portfolioservice.service;

import com.stock.portfolioservice.apenFeign.MarketDataClient;
import com.stock.portfolioservice.model.dtos.StockPrice;
import com.stock.portfolioservice.model.entity.Holding;
import com.stock.portfolioservice.repository.HoldingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PortfolioService {
    private final HoldingRepository holdingRepository;
    private final MarketDataClient marketDataClient;

    /***
     * Get portfolio with current P&L calculate
     */
    public Map<String, Object> getPortfolio(String userId) {
        List<Holding> holdings = holdingRepository.findByUserId(userId);
        List<Map<String, Object>> portfolioItems = new ArrayList<>();
        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal currentValue = BigDecimal.ZERO;

        for (Holding holding: holdings){
            try {
                //Get current market price
                StockPrice priceData = marketDataClient.getCurrentPrice(holding.getSymbol());
                BigDecimal currentPrice = new BigDecimal(String.valueOf(priceData.getPrice()));
                BigDecimal holdingValue = currentPrice.multiply(BigDecimal.valueOf(holding.getQuantity()));
                BigDecimal investedValue = holding.getTotalInvested();
                BigDecimal pnl = holdingValue.subtract(investedValue);
                BigDecimal pnlPercent = pnl.divide(investedValue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(4, RoundingMode.HALF_UP);
                Map<String, Object> item = new HashMap<>();
                item.put("symbol",holding.getSymbol() );
                item.put("quantity", holding.getQuantity());
                item.put("averageBuyPrice", holding.getAverageBuyPrice());
                item.put("currentPrice", currentPrice);
                item.put("currentValue", holdingValue);
                item.put("invested", investedValue);
                item.put("pnl", pnl);
                item.put("pnlPercent", pnlPercent);
                item.put("isProfit", pnl.compareTo(BigDecimal.ZERO) > 0);

                portfolioItems.add(item);
                totalInvested = totalInvested.add(investedValue);
                currentValue = currentValue.add(holdingValue);


            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        BigDecimal totalPnl = currentValue.subtract(totalInvested);
        BigDecimal totalPnlPercent = totalInvested.compareTo(BigDecimal.ZERO) > 0
                ? totalPnl.divide(totalInvested, 4, RoundingMode.HALF_UP)
                  .multiply(BigDecimal.valueOf(100))
                  .setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        Map<String, Object> portfolio = new HashMap<>();
        portfolio.put("userId", userId);
        portfolio.put("holdings", portfolioItems);
        portfolio.put("totalInvested", totalInvested);
        portfolio.put("currentValue", currentValue);
        portfolio.put("totalPnl", totalPnl);
        portfolio.put("totalPnlPercent", totalPnlPercent);
        portfolio.put("isProfit", totalInvested.compareTo(BigDecimal.ZERO) > 0);

        return portfolio;
    }
}
