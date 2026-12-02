package com.stock.orderservice.service;

import com.stock.orderservice.model.dtos.OrderRequest;
import com.stock.orderservice.model.dtos.StockPrice;
import com.stock.orderservice.model.dtos.UserResponse;
import com.stock.orderservice.model.entity.Order;
import com.stock.orderservice.model.enums.OrderStatus;
import com.stock.orderservice.model.enums.OrderType;
import com.stock.orderservice.openFeign.MarketDataClient;
import com.stock.orderservice.openFeign.UserRequestClient;
import com.stock.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    private final OrderRepository orderRepository;
    private final MarketDataClient marketDataClient;
    private final UserRequestClient userRequestClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public static final String ORDER_EXECUTED_TOPIC = "order.executed";
    public static final String ORDER_FAILED_TOPIC = "order.failed";


    /***
     * Place a SELL or BUY order
     * Flow:
     *      1- Check if user exist -> we call userRequestClient
     *      1- Get Current price for Market Data -> we call marketDataClient
     *      2- Calculate total amount
     *      3- Execute
     *      4- Publish order event to kafka
     * @param request
     * @return
     */
    public Order placeOrder(OrderRequest request){
        // Step 1
        UserResponse userResponse = userRequestClient.getUserById(request.getUserId());
        if(userResponse == null || !userResponse.getId().equals(request.getUserId())){
            throw new RuntimeException("Order not placed -> User not found: " + request.getUserId());
        }
        // Step 2
        StockPrice stockPrice = marketDataClient.getCurrentPrice(request.getSymbol());
        if(stockPrice == null || !stockPrice.getSymbol().equals(request.getSymbol())){
            throw new RuntimeException("Order not placed -> Something wrong ");
        }
        BigDecimal currentPrice = stockPrice.getPrice();

        //Step 3
        BigDecimal totalAmount = currentPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        //Step 4
        Order order = Order.builder()
                .price(currentPrice)
                .symbol(request.getSymbol())
                .quantity(request.getQuantity())
                .status(OrderStatus.PENDING)
                .type(request.getType())
                .totalAmount(totalAmount)
                .build();
        Order savedOrder = orderRepository.save(order);

        try {
            if (savedOrder.getType() == OrderType.BUY){
                userRequestClient.deductFunds(request.getUserId(), totalAmount);
            }else {
                userRequestClient.creditFunds(request.getUserId(), totalAmount);
            }
            savedOrder.setStatus(OrderStatus.EXECUTED);
            savedOrder.setExecutedAt(LocalDateTime.now());
            orderRepository.save(savedOrder);

            // Step 5
            publishKafkaEvent(ORDER_EXECUTED_TOPIC, savedOrder, null);


        } catch (RuntimeException e) {
            savedOrder.setStatus(OrderStatus.FAILED);
            savedOrder.setFailureReason(e.getMessage());
            orderRepository.save(savedOrder);
            publishKafkaEvent(ORDER_FAILED_TOPIC, savedOrder, e.getMessage());

            throw new RuntimeException(e.getMessage());
        }


        return savedOrder;
    }

    private void publishKafkaEvent(String eventTopic, Order order, String reason) {
        Map<String, Object> orderEvent = new HashMap<>();
        orderEvent.put("orderId", order.getId());
        orderEvent.put("userId", order.getUserId());
        orderEvent.put("quantity", order.getQuantity());
        orderEvent.put("symbol", order.getSymbol());
        orderEvent.put("totalAmount", order.getTotalAmount());
        orderEvent.put("price", order.getPrice());
        orderEvent.put("type", order.getType());
        orderEvent.put("status", order.getStatus());
        if (reason != null) orderEvent.put("reason", reason);



        kafkaTemplate.send(ORDER_EXECUTED_TOPIC, order.getId(), orderEvent);
    }

    public Order getOrderById(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(()->new RuntimeException("Order not found: " + orderId));
    }

    public List<Order> getOrderListByUserId(String userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
