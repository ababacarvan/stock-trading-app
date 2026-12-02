package com.stock.orderservice.controller.mcp;

import com.stock.orderservice.model.dtos.OrderRequest;
import com.stock.orderservice.model.entity.Order;
import com.stock.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderMcpController {
    private final OrderService orderService;

    @McpTool(description = "Place new order {User id, OrderRequest}")
    public ResponseEntity<Order> placeOrder(@McpArg(description = "X-User-Id") String userId, @McpArg(description = "OrderRequest") OrderRequest request){
        request.setUserId(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(request));
    }
    @McpTool(description = "Get order by order Id and user id")
    public ResponseEntity<Order> getOrder(@McpArg(description = "Order Id") String orderId, @McpArg(description = "X-User-Id") String userId){
        Order order = orderService.getOrderById(orderId);
        if (!order.getUserId().equals(userId)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(order);
    }
    @McpTool(description = "Get my order List by user-id")
    public ResponseEntity<List<Order>> getOrderListByUserId(@McpArg(description = "X-User-Id") String userId){
        return ResponseEntity.ok(orderService.getOrderListByUserId(userId));
    }
}
