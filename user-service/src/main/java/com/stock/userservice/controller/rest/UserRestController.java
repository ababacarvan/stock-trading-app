package com.stock.userservice.controller.rest;

import com.stock.userservice.model.dtos.AuthResponse;
import com.stock.userservice.model.dtos.LoginRequest;
import com.stock.userservice.model.dtos.RegisterRequest;
import com.stock.userservice.model.dtos.UserResponse;
import com.stock.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping(path = "/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserRestController {
    private final UserService userService;
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request){
        return ResponseEntity.ok(userService.login(request));
    }
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(@RequestHeader("X-User-Id") String userId){
        return ResponseEntity.ok(userService.getUserById(userId));
    }
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable String userId){
        return ResponseEntity.ok(userService.getUserById(userId));
    }
    @PostMapping("/funds/add/{userId}")
    public ResponseEntity<UserResponse> addFunds(@PathVariable String userId, @RequestParam BigDecimal amount){
        return ResponseEntity.ok(userService.addFunds(userId, amount));
    }
    @PostMapping("/funds/deduct/{userId}")
    public ResponseEntity<UserResponse> deductFunds(@PathVariable String userId, @RequestParam BigDecimal amount){
        return ResponseEntity.ok(userService.deductFunds(userId, amount));
    }

    @PostMapping("/funds/credit/{userId}")
    public ResponseEntity<UserResponse> creditFunds(@PathVariable String userId, @RequestParam BigDecimal amount){
        return ResponseEntity.ok(userService.creditFunds(userId, amount));
    }
}
