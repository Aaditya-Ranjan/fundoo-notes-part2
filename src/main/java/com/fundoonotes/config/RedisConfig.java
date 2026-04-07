package com.fundoonotes.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * RedisConfig - configures Redis connection, serialization, and cache manager
 *
 * Study note from doc:
 * "Redis is an in-memory data store used for caching, token lookup,
 *  session-like fast access, counters, expiry-based data, and pub/sub."
 *
 * Key beans:
 * - RedisTemplate<String, Object> : used manually (tokenCacheService, OTP store)
 * - CacheManager : used by @Cacheable, @CachePut, @CacheEvict annotations
 *
 * Serialization:
 * - Keys   : StringRedisSerializer (human-readable keys in Redis)
 * - Values : GenericJackson2JsonRedisSerializer (JSON objects stored as strings)
 *
 * Default TTL: 10 minutes for all cache entries
 */
@Configuration
@EnableCaching
public class RedisConfig {

    /**
     * RedisTemplate<String, Object>
     * Used in TokenCacheService for manual Redis operations
     * (OTP store, token blacklist, reset code storage)
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory connectionFactory) {

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Keys stored as plain strings (easy to read in Redis CLI)
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // Values stored as JSON (human-readable, type-safe)
        GenericJackson2JsonRedisSerializer jsonSerializer =
                new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }

    /**
     * CacheManager backed by Redis
     * Used automatically by @Cacheable, @CachePut, @CacheEvict
     * Default TTL: 10 minutes
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration config = RedisCacheConfiguration
                .defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))         // default 10 min TTL
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();               // don't cache null results

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }
}
