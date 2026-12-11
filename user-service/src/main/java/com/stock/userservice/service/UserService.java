package com.stock.userservice.service;

import com.stock.userservice.exceptions.BusinessException;
import com.stock.userservice.exceptions.DuplicateResourceException;
import com.stock.userservice.exceptions.ResourceNotFoundException;
import com.stock.userservice.model.dtos.AuthResponse;
import com.stock.userservice.model.dtos.LoginRequest;
import com.stock.userservice.model.dtos.RegisterRequest;
import com.stock.userservice.model.dtos.UserResponse;
import com.stock.userservice.model.entity.User;
import com.stock.userservice.model.enums.UserStatus;
import com.stock.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final JwtService jwtService;

    private static final String USER_REGISTER_SUCCESSFULLY_TOPIC = "user.registered";


    public AuthResponse register(RegisterRequest request) {
        log.info("Registering user: {}", request.getEmail());
        if(userRepository.existsByEmail(request.getEmail())){
            throw new DuplicateResourceException("Email already exist");
        }
        User user = User.builder()
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .walletBalance(
                        request.getInitialDeposit() != null && request.getInitialDeposit().compareTo(BigDecimal.ZERO) > 0
                        ? request.getInitialDeposit()
                                : BigDecimal.valueOf(10000)
                )
                .status(UserStatus.ACTIVATE)
                .password(passwordEncoder.encode(request.getPassword()))
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered id: {}", savedUser.getId());

        Map<String, Object> userEvent = new HashMap<>();
        userEvent.put("userId", savedUser.getId());
        userEvent.put("firstName", savedUser.getFirstName());
        userEvent.put("lastName", savedUser.getLastName());
        userEvent.put("walletBalance", savedUser.getWalletBalance());
        kafkaTemplate.send(USER_REGISTER_SUCCESSFULLY_TOPIC, savedUser.getId(), userEvent);

        String accessToken = jwtService.generateAccessToken(
                savedUser.getId(),
                savedUser.getEmail()
        );

        String refreshToken = jwtService.generateRefreshToken(
                savedUser.getId()
        );


        return buildAuthResponse(savedUser, accessToken, refreshToken);

    }

    public AuthResponse login(LoginRequest request) {
        log.info("New connexion: {}", request.getEmail());
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(()->new ResourceNotFoundException("Email not exist"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new ResourceNotFoundException("Email or Password not valid");
        }
        String accessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getEmail()
        );

        String refreshToken = jwtService.generateRefreshToken(
                user.getId()
        );
        return buildAuthResponse(user, accessToken, refreshToken);
    }

    public UserResponse getUserById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(()->new ResourceNotFoundException("User not found: "+ userId));
        return buildToUserResponse(user);
    }

    public UserResponse addFunds(String userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(()->new ResourceNotFoundException("User not found: "+ userId));
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <=0){
            throw new BusinessException("amount must be positive or null");
        }
        user.setWalletBalance(user.getWalletBalance().add(amount));
        userRepository.save(user);
        return buildToUserResponse(user);
    }

    public UserResponse deductFunds(String userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(()->new ResourceNotFoundException("User not found: "+ userId));
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <=0){
            throw new BusinessException("amount must be positive or null");
        }
        if (amount.compareTo(user.getWalletBalance()) > 0){
            throw new BusinessException("Insufficient balance. ");
        }
        user.setWalletBalance(user.getWalletBalance().subtract(amount));
        userRepository.save(user);
        return buildToUserResponse(user);
    }
    public UserResponse creditFunds(String userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(()->new ResourceNotFoundException("User not found: "+ userId));
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <=0){
            throw new BusinessException("amount must be positive or null");
        }
        user.setWalletBalance(user.getWalletBalance().add(amount));
        userRepository.save(user);
        return buildToUserResponse(user);
    }


    private UserResponse buildToUserResponse(User user) {
        UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .walletBalance(user.getWalletBalance())
                .status(user.getStatus().toString())
                .createdAt(user.getCreatedAt())
                .build();
        return userResponse;
    }
    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        AuthResponse authResponse = AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .walletBalance(user.getWalletBalance())
                .status(user.getStatus().toString())
                .createdAt(user.getCreatedAt())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
        return authResponse;
    }



}
