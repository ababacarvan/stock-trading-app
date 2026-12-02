
package com.stock.marketdataservice.config;

import tools.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper) {

        RedisTemplate<String, Object> redisTemplate =
                new RedisTemplate<>();

        redisTemplate.setConnectionFactory(connectionFactory);

        // Serialization des clés
        redisTemplate.setKeySerializer(
                new StringRedisSerializer()
        );

        // Serialization des valeurs en JSON
        JacksonJsonRedisSerializer<Object> jsonSerializer =
                new JacksonJsonRedisSerializer<>(
                        objectMapper,
                        Object.class
                );

        redisTemplate.setValueSerializer(jsonSerializer);

        // Serialization des Hash
        redisTemplate.setHashKeySerializer(
                new StringRedisSerializer()
        );

        redisTemplate.setHashValueSerializer(jsonSerializer);

        return redisTemplate;
    }
}
