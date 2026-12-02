package com.stock.orderservice.openFeign;

import com.stock.orderservice.model.dtos.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "user-service", path = "/api/users")
public interface UserRequestClient {
    @GetMapping("/{userId}")
    UserResponse getUserById(@PathVariable String userId);
    @PostMapping("/funds/add/{userId}")
    UserResponse addFunds(@PathVariable String userId, @RequestParam BigDecimal amount);
    @PostMapping("/funds/deduct/{userId}")
    UserResponse deductFunds(@PathVariable String userId, @RequestParam BigDecimal amount);

    @PostMapping("/funds/credit/{userId}")
    UserResponse creditFunds(@PathVariable String userId, @RequestParam BigDecimal amount);
}
