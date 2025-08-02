package com.example.ppob.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
// import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
// import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.example.ppob.infrastructure.exception.PPOBCustomException;

@Configuration
@Slf4j
public class RedisConfig {

    @Bean
    JedisConnectionFactory jedisConnectionFactory() {
        JedisConnectionFactory factory = new JedisConnectionFactory();
        try {
            factory.start(); // 🔑 Inisialisasi factory
            RedisConnection connection = factory.getConnection();
            String pong = connection.ping();
            System.out.println("✅ Redis connection established successfully. PING response: " + pong);
            connection.close();
        } catch (PPOBCustomException e) {
            throw new PPOBCustomException(500, e.getMessage());
        }
        return factory;
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(JedisConnectionFactory jedisConnectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(jedisConnectionFactory);
        return template;
    }
}
