package com.example.bouncer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * Redis Configuration Class
 *
 * TODO: Implement Redis connection setup
 *
 * What you need to do:
 * 1. Add @Configuration annotation (already added)
 * 2. Create a @Bean method for RedisConnectionFactory
 *    - Use LettuceConnectionFactory (recommended) or JedisConnectionFactory
 *    - Inject properties from application.properties using @Value or Environment
 * 3. Create a @Bean method for RedisTemplate<String, Object>
 *    - Configure key/value serializers (StringRedisSerializer, GenericJackson2JsonRedisSerializer)
 * 4. Optional: Create a @Bean for StringRedisTemplate if you need string-only operations
 *
 * Example dependencies you'll use:
 * - org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
 * - org.springframework.data.redis.core.RedisTemplate
 * - org.springframework.data.redis.serializer.*
 */
@Configuration
public class RedisConfig {

    // TODO: Inject Redis properties from application.properties
     @Value("${spring.data.redis.host}") private String host;
     @Value("${spring.data.redis.port}") private int port;

    /**
     * Creates Redis connection factory
     * TODO: Implement connection to Redis server using Lettuce or Jedis
     */
     @Bean
     public RedisConnectionFactory redisConnectionFactory() {
         // TODO: Create and configure LettuceConnectionFactory
         return null;
     }

    /**
     * Creates RedisTemplate for Redis operations
     * TODO: Configure serializers for keys and values
     */
     @Bean
     public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
         // TODO: Create RedisTemplate and set serializers
         return null;
     }
}
