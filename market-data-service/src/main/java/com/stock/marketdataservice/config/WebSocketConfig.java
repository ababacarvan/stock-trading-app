package com.stock.marketdataservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/***
 * How it works:
 * 1- Client connects to /ws endpoint
 * 2- Client subscribes to /topic/prices/{symbol}
 * 3- Server publishes prices updated to that topic
 * 4- Client receives update in real time - no polling needed
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry){
        //Topics prefix with /topic -> broadcast to all subscribers
        registry.enableSimpleBroker("/topic");

        /***
         *         Application destination prefix
         *         Clients message to /app/** are routed to @MessageMapping methods
         */
        registry.setApplicationDestinationPrefixes("/app");

    }
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry){
        /***
         * Websocket endpoint - Clients connect here
         *
         */
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
