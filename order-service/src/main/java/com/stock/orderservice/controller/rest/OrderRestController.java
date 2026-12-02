package com.stock.orderservice.controller.rest;

import com.stock.orderservice.model.dtos.OrderRequest;
import com.stock.orderservice.model.entity.Order;
import com.stock.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api/orders")
@RequiredArgsConstructor
public class OrderRestController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestHeader("X-User-Id") String userId, @RequestBody OrderRequest request){
        request.setUserId(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(request));
    }
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrder(@PathVariable String orderId, @RequestHeader("X-User-Id") String userId){
        Order order = orderService.getOrderById(orderId);
        if (!order.getUserId().equals(userId)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(order);
    }
    @GetMapping("/my-orders")
    public ResponseEntity<List<Order>> getOrderListByUserId(@RequestHeader("X-User-Id") String userId){
        return ResponseEntity.ok(orderService.getOrderListByUserId(userId));
    }
}
