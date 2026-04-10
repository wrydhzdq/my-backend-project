package com.smartcanteen.dish.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {

        // 1. 创建 JSON 序列化器
        GenericJackson2JsonRedisSerializer jsonSerializer = createJsonSerializer();

        // 2. 公共配置（所有缓存共享）
        RedisCacheConfiguration baseConfig = RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer))
                .disableCachingNullValues();

        // 3. 不同业务的缓存配置（随机过期时间，防雪崩）
        Map<String, RedisCacheConfiguration> configMap = new HashMap<>();

        // 菜品详情：1-1.5小时随机
        configMap.put("dish", baseConfig.entryTtl(Duration.ofSeconds(getRandomTtl(3600, 5400))));

        // 菜品列表：30-60分钟随机
        configMap.put("dishList", baseConfig.entryTtl(Duration.ofSeconds(getRandomTtl(1800, 3600))));

        // 热门菜品：10-20分钟随机
        configMap.put("hotDishes", baseConfig.entryTtl(Duration.ofSeconds(getRandomTtl(600, 1200))));

        // 菜品分类：2-3小时随机
        configMap.put("categories", baseConfig.entryTtl(Duration.ofSeconds(getRandomTtl(7200, 10800))));

        // 用户信息：30-60分钟随机
        configMap.put("user", baseConfig.entryTtl(Duration.ofSeconds(getRandomTtl(1800, 3600))));

        // 4. 构建缓存管理器
        return RedisCacheManager.builder(factory)
                .cacheDefaults(baseConfig.entryTtl(Duration.ofMinutes(30)))  // 默认30分钟
                .withInitialCacheConfigurations(configMap)
                .transactionAware()
                .build();
    }

    /**
     * 创建 JSON 序列化器
     */
    private GenericJackson2JsonRedisSerializer createJsonSerializer() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
        return new GenericJackson2JsonRedisSerializer(objectMapper);
    }

    /**
     * 生成随机过期时间（秒）
     */
    private long getRandomTtl(long min, long max) {
        return min + (long) (Math.random() * (max - min));
    }
}