package com.atguigu.lease.common.redis;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

@Configuration
public class RedisConfiguration {

    @Bean
    public RedisTemplate<String,Object> redisTemplate(RedisConnectionFactory redisConnectionFactory){
        //创建RedisTemplate对象，并设置其使用的连接工厂，使其能够连接到配置的Redis服务器。
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        // Key 使用 String 序列化器
        redisTemplate.setKeySerializer(RedisSerializer.string());
        // Value 使用 Java 默认序列化器性能更好，支持跨语言）
        redisTemplate.setValueSerializer(RedisSerializer.json());

        return redisTemplate;
    }
}
