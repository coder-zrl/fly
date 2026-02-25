package com.bird.fly.infrastructure.redis;

import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.async.RedisAsyncCommands;
import io.lettuce.core.api.sync.RedisCommands;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * @author coder-zrl@qq.com
 * Created on 2023-12-07
 * Redis命名空间枚举
 */
public enum RedisNameSpace {
    REDIS_LOCK("redisLock"),
    TEST("test"),
    USER("user"),
    ;

    private final String keyPrefix;

    RedisNameSpace(String keyPrefix) {
        this.keyPrefix = keyPrefix;
    }

    public String getKeyPrefix() {
        return keyPrefix;
    }

    /**
     * 生成带命名空间前缀的 Redis key
     */
    public String toRedisKey(Object... values) {
        StringBuilder sb = new StringBuilder(keyPrefix);
        for (Object value : values) {
            sb.append(":").append(value);
        }
        return sb.toString();
    }

    // ============ 以下为连接管理，通过 Spring 注入 ============

    private static RedisClusters redisClusters;

    /**
     * 获取同步命令客户端
     */
    public RedisCommands<String, String> getSyncClient() {
        return getConnection().sync();
    }

    /**
     * 获取异步命令客户端
     */
    public RedisAsyncCommands<String, String> getAsyncClient() {
        return getConnection().async();
    }

    private StatefulRedisConnection<String, String> getConnection() {
        if (redisClusters == null) {
            throw new IllegalStateException("RedisClusters not initialized. Ensure Spring context is fully loaded.");
        }
        return redisClusters.getConnection();
    }

    /**
     * Spring 注入器
     * 用于将 RedisClusters 注入到枚举中
     */
    @Component
    public static class RedisNameSpaceInjector {
        @Autowired
        public void setRedisClusters(RedisClusters redisClusters) {
            RedisNameSpace.redisClusters = redisClusters;
        }
    }
}
