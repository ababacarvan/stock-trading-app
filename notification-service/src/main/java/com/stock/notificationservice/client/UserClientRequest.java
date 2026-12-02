package com.stock.notificationservice.client;

import com.stock.notificationservice.model.dtos.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", path = "api/users")
public interface UserClientRequest {
    @GetMapping("/{userId}")
    UserResponse getUserById(@PathVariable String userId);
}
