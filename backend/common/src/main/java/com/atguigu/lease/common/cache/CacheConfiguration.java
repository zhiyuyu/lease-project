package com.atguigu.lease.common.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfiguration {

    /**
     * 使用 Caffeine 作为本地缓存管理器
     * 如果没有引入 Caffeine，会使用 SimpleCacheManager（基于 ConcurrentHashMap）
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();

        // 设置 Caffeine 缓存参数
        cacheManager.setCaffeine(Caffeine.newBuilder()
                // 初始容量
                .initialCapacity(100)
                // 最大条目数
                .maximumSize(10000)
                // 写入后 5 分钟过期
                .expireAfterWrite(5, TimeUnit.MINUTES)
                // 访问后 3 分钟过期
                .expireAfterAccess(3, TimeUnit.MINUTES));

        return cacheManager;
    }
}