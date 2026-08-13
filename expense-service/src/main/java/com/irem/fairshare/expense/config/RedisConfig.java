package com.irem.fairshare.expense.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;
import java.util.Map;

/**
 * Cache configuration. Two named caches with different TTLs:
 * balances (5 min, evicted on new expense) and members (10 min).
 */
@Configuration
@EnableCaching
public class RedisConfig {

    public static final String CACHE_BALANCES = "balances";
    public static final String CACHE_MEMBERS = "members";

    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration base = RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        return RedisCacheManager.builder(connectionFactory)
                .withInitialCacheConfigurations(Map.of(
                        CACHE_BALANCES, base.entryTtl(Duration.ofMinutes(5)),
                        CACHE_MEMBERS, base.entryTtl(Duration.ofMinutes(10))
                ))
                .build();
    }
}
