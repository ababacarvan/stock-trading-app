package com.stock.portfolioservice.consumer;

import com.stock.portfolioservice.model.entity.Holding;
import com.stock.portfolioservice.repository.HoldingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class PortfolioEventConsumer {
    private final HoldingRepository holdingRepository;

    @KafkaListener(topics = "order.executed", groupId = "portfolio-service-group")
    public void ConsumerOrderExecutedTopic(@Payload Map<String, Object> payload){
        log.info("Consume Order Executed Topic {} {}", payload.get("userId").toString(), payload.get("symbol").toString());
        try {
            String orderId = (String) payload.get("orderId");
            String userId = (String) payload.get("userId");
            String symbol = (String) payload.get("symbol");
            String type = (String) payload.get("type");
            String status = (String) payload.get("status");
            int quantity = Integer.parseInt(payload.get("quantity").toString());
            BigDecimal totalAmount = new BigDecimal(payload.get("TotalAmount").toString());
            BigDecimal price = new BigDecimal(payload.get("price").toString());

            if ("BUY".equals(type)){
                addHolding(userId, symbol, quantity, price);
            } else if ("SELL".equals(type)) {
                removeHolding(userId, symbol, quantity);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void removeHolding(String userId, String symbol, int quantity) {
        Holding holding = holdingRepository.findByUserIdAndSymbol(userId, symbol)
                .orElseThrow(()-> new RuntimeException("Holding not found"+ userId + symbol));
        if (holding.getQuantity() < quantity){
            throw new RuntimeException("Insufficient to sell");
        }
        int newQuantity = holding.getQuantity() - quantity;
        if(newQuantity == 0){
            holdingRepository.delete(holding);
            log.warn("Holding removed successfully");
        }else {
            BigDecimal newInvested = holding.getAverageBuyPrice()
                    .multiply(BigDecimal.valueOf(quantity));
            holding.setQuantity(newQuantity);
            holding.setTotalInvested(newInvested);
            holding.setUpdatedAt(LocalDateTime.now());
            holdingRepository.save(holding);
            log.info("Holding updated successfully ");
        }

    }

    /***
     * Add or Update Holding after BUY order
     * Calculate new average by price
     * @param userId
     * @param symbol
     * @param quantity
     * @param price
     */
    private void addHolding(String userId, String symbol, int quantity, BigDecimal price) {
        Holding holding = holdingRepository.findByUserIdAndSymbol(userId, symbol)
                .orElse(null);
        if (holding == null){
            /*
            *First Time buying this stock
             */
            holding = Holding.builder()
                    .symbol(symbol)
                    .userId(userId)
                    .quantity(quantity)
                    .companyName(symbol)
                    .averageBuyPrice(price)
                    .totalInvested(price.multiply(BigDecimal.valueOf(quantity)))
                    .build();

        }else{
            /**
             * Already holding in this stock - Update average price
             */
            int newQuantity = holding.getQuantity() + quantity;
            BigDecimal newInvested = holding.getTotalInvested()
                    .add(price.multiply(BigDecimal.valueOf(quantity)));
            BigDecimal newAvrPercent = newInvested.divide(BigDecimal.valueOf(newQuantity), 2, RoundingMode.HALF_UP);
            holding.setQuantity(newQuantity);
            holding.setTotalInvested(newInvested);
            holding.setAverageBuyPrice(newAvrPercent);
            holding.setUpdatedAt(LocalDateTime.now());

        }
        holdingRepository.save(holding);
        log.info("Holding updated successfully");
    }
}
