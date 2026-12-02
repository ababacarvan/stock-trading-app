package com.stock.portfolioservice.controller.rest;

import com.stock.portfolioservice.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(path = "/api/portfolio")
@RequiredArgsConstructor
public class PortfolioRestController {
    private final PortfolioService portfolioService;

    /***
     * Get my portfolio with live P & L
     * @param userId
     * @return
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getMyPortfolio(@RequestHeader("X-User-Id") String userId){
        return ResponseEntity.ok(portfolioService.getPortfolio(userId));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getPortfolio(@PathVariable String userId){
        return ResponseEntity.ok(portfolioService.getPortfolio(userId));
    }

}
