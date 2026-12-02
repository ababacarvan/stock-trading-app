package com.stock.aiagentic.controller;

import com.stock.aiagentic.agent.StockAIAgent;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/ai")
public class StockAiController {
    private StockAIAgent stockAIAgent;

    public StockAiController(StockAIAgent stockAIAgent) {
        this.stockAIAgent = stockAIAgent;
    }


    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(@RequestParam(name = "query", defaultValue = "Bonjour") String query) {

        return stockAIAgent.chat(query);

    }
}
