package com.stock.marketdataservice.service;

import com.stock.marketdataservice.model.dtos.StockPrice;
import com.stock.marketdataservice.model.entity.Stock;
import com.stock.marketdataservice.repository.StockRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class MarketDataService {
    private final StockRepository stockRepository;
    private final Random random = new Random();
    private final Map<String, StockPrice> stockPrices = new ConcurrentHashMap<>();
    private final RedisTemplate<String, Object> redisTemplate;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String KEY_PREFIX = "stock:price";
    private static final String PRICE_UPDATED_TOPIC = "stock.price.updated";


    /***
     * Initialize stock price
     * @PostConstruct -> runs when context is ready
     */
    @PostConstruct
    public void initializePrices(){
        log.info("Loading stock data ....");
        List<Stock> stocks = stockRepository.findByActiveTrue();
        if (stocks.isEmpty()){
            log.warn("No active stock found");
        }
        stocks.forEach(s->{
            StockPrice stockPrice = StockPrice.builder()
                    .symbol(s.getSymbol())
                    .companyName(s.getCompanyName())
                    .price(s.getInitialPrice())
                    .open(s.getInitialPrice())
                    .high(s.getInitialPrice())
                    .low(s.getInitialPrice())
                    .change(BigDecimal.ZERO)
                    .changePercent(BigDecimal.ZERO)
                    .volume(0L)
                    .timeStamp(LocalDateTime.now())
                    .build();
            stockPrices.put(s.getSymbol(), stockPrice);
        });
    }

    /***
      *   Scheduled price update -> every 2seconds
     */
    @Scheduled(fixedRateString = "${market.price-update-interval}")
    public void updatePrice(){
        if (stockPrices.isEmpty()){
            log.warn("No stock loaded");
        }
        stockPrices.forEach((symbol, currentPrice)->{
            BigDecimal oldPrice = currentPrice.getPrice();
            //+-0.5 price movement
            double priceMovement = (random.nextDouble() -0.5) * 0.5;

            BigDecimal priceChange = oldPrice.multiply(BigDecimal.valueOf(priceMovement / 100).setScale(2, RoundingMode.HALF_UP));
            BigDecimal newPrice = oldPrice.add(priceChange).setScale(2,RoundingMode.HALF_UP);

            //Prevent negative price
            if(newPrice.compareTo(BigDecimal.valueOf(1)) < 0){
                newPrice = BigDecimal.valueOf(1);
            }
            BigDecimal changeAmount = newPrice
                    .subtract(currentPrice.getOpen())
                    .setScale(2,RoundingMode.HALF_UP);

            BigDecimal percentChange = changeAmount
                    .divide(currentPrice.getOpen(),4,RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);

            //Update high and low
            BigDecimal newHigh = newPrice
                    .compareTo(currentPrice.getHigh()) > 0
                    ? newPrice : currentPrice.getHigh();

            BigDecimal newLow = newPrice
                    .compareTo(currentPrice.getLow()) < 0
                    ? newPrice : currentPrice.getLow();

            currentPrice.setPrice(newPrice);
            currentPrice.setChange(changeAmount);
            currentPrice.setLow(newLow);
            currentPrice.setHigh(newHigh);
            currentPrice.setChangePercent(percentChange);
            currentPrice.setTimeStamp(LocalDateTime.now());

            //1. Cache in redis
            redisTemplate.opsForValue()
                    .set(KEY_PREFIX + symbol,currentPrice);

            //2. Broadcast via websocket -> All client
            simpMessagingTemplate.convertAndSend("/topic/prices" + symbol, currentPrice);

            //Publish kafka event
            Map<String, Object> priceUpdated = new HashMap<>();
            priceUpdated.put("symbol", symbol);
            priceUpdated.put("price", newPrice);
            priceUpdated.put("timestamp", LocalDateTime.now().toString());

            kafkaTemplate.send(PRICE_UPDATED_TOPIC, symbol, priceUpdated);
        });

        log.debug("Prices updated {}", stockPrices.size());
    }

    /***
     * Get current price from Redis
     */

    public StockPrice getPrice(String symbol) {
        Object cached = redisTemplate.opsForValue().get(KEY_PREFIX + symbol);
        if (cached != null){
            return (StockPrice) cached;
        }
        //Fallback
        StockPrice price = stockPrices.get(symbol.toUpperCase());
        if(price==null){
            throw new RuntimeException("Stock not found: " + symbol);
        }
        return price;
    }

    /***
     * Get all actives stock prices
     * @return
     */
    public List<StockPrice> getAllPrices() {
        return stockPrices.values().stream().toList();
    }

    /***
     * Get all stocks
     * @return
     */
    public List<Stock> getStockList() {
        return stockRepository.findAll();
    }
}
