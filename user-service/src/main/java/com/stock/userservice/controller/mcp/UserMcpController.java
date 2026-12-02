package com.stock.userservice.controller.mcp;

import com.stock.userservice.model.dtos.AuthResponse;
import com.stock.userservice.model.dtos.LoginRequest;
import com.stock.userservice.model.dtos.RegisterRequest;
import com.stock.userservice.model.dtos.UserResponse;
import com.stock.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
@Component
@RequiredArgsConstructor
public class UserMcpController {
    private final UserService userService;
    @McpTool(description = "Save or register new user with Register Request(firstname, lastname, email, password, phone..)")
    public ResponseEntity<AuthResponse> register(@McpArg(description = "Request body") RegisterRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }
    @McpTool(description = "Login user with Request(email, password)")
    public ResponseEntity<AuthResponse> login(@McpArg(description = "Request data") LoginRequest request){
        return ResponseEntity.ok(userService.login(request));
    }
    @McpTool(description = "Get my profile with Request header user Id")
    public ResponseEntity<UserResponse> getMyProfile(@McpArg(description = "User id") String userId){
        return ResponseEntity.ok(userService.getUserById(userId));
    }
    @McpTool(description = "Get user profile by user id")
    public ResponseEntity<UserResponse> getUserById(@McpArg(description = "User Id") String userId){
        return ResponseEntity.ok(userService.getUserById(userId));
    }
    @McpTool(description = "Add funds to user with (user id and amount). Amount  must not be positive")
    public ResponseEntity<UserResponse> addFunds(@McpArg(description = "User id") String userId, @McpArg(description = "Amount") BigDecimal amount){
        return ResponseEntity.ok(userService.addFunds(userId, amount));
    }
    @McpTool(description = "Deduct funds to user with (user id and amount). Amount  must not be positive")
    public ResponseEntity<UserResponse> deductFunds(@McpArg(description = "user id") String userId, @McpArg(description = "Amount") BigDecimal amount){
        return ResponseEntity.ok(userService.deductFunds(userId, amount));
    }

    @McpTool(description = "Credit funds to user with (user id and amount). Amount  must not be positive")
    public ResponseEntity<UserResponse> creditFunds(@McpArg(description = "User id") String userId, @McpArg(description = "Amount") BigDecimal amount){
        return ResponseEntity.ok(userService.creditFunds(userId, amount));
    }
}
