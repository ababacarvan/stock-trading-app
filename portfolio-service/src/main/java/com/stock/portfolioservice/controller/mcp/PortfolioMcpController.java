package com.stock.portfolioservice.controller.mcp;

import com.stock.portfolioservice.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PortfolioMcpController {
    private final PortfolioService portfolioService;

    @McpTool(description = "Get my portfolio with live P & L @param userId ")
    public ResponseEntity<Map<String, Object>> getMyPortfolio(@McpArg(description = "X-User-Id") String userId){
        return ResponseEntity.ok(portfolioService.getPortfolio(userId));
    }

    @McpTool(description = "Get portfolio with live P & L @param userId ")
    public ResponseEntity<Map<String, Object>> getPortfolio(@McpArg(description = "user id") String userId){
        return ResponseEntity.ok(portfolioService.getPortfolio(userId));
    }
}
