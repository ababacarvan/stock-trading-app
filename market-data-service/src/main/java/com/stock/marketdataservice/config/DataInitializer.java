package com.stock.marketdataservice.config;

import com.stock.marketdataservice.model.entity.Stock;
import com.stock.marketdataservice.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
@Order(1)
public class DataInitializer implements CommandLineRunner {
    private final StockRepository stockRepository;
    @Override
    public void run(String... args) throws Exception {
        log.info("Initializing data ...");
        List<Stock> list = List.of(
                new Stock("APPLE","VAN APPLE", BigDecimal.valueOf(125000),"NASDAQ","C CFA",true),
                new Stock("MOUSE","MOS SERVICE", BigDecimal.valueOf(1000),"NASDAQ","C CFA",true),
                new Stock("KEYBOARD","MOS SERVICE", BigDecimal.valueOf(5000),"NASDAQ","C CFA",true),
                new Stock("MACBOOK","VAN APPLE", BigDecimal.valueOf(500000),"NASDAQ","C CFA",true)
        );

        stockRepository.saveAll(list);
        log.info("Stock initializing successfully....");
    }
}
