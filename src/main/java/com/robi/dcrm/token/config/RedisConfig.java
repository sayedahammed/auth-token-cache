package com.robi.dcrm.token.config;

import com.robi.dcrm.token.model.CachedTokenInfo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // 1. Standard String Serializer for keys
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // 2. FIX: Use an explicitly typed Jackson serializer instead of the Generic one
        // This forces Jackson to always deserialize data directly into CachedTokenInfo
        JacksonJsonRedisSerializer<CachedTokenInfo> tokenSerializer = 
                new JacksonJsonRedisSerializer<>(CachedTokenInfo.class);
        
        template.setValueSerializer(tokenSerializer);
        template.setHashValueSerializer(tokenSerializer);
        
        return template;
    }
}
