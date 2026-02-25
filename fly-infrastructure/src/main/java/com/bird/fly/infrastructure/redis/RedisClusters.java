package com.bird.fly.infrastructure.redis;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.resource.ClientResources;
import io.lettuce.core.resource.DefaultClientResources;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author coder-zrl@qq.com
 * Created on 2023-12-07
 * Redis连接管理器
 * 配置项前缀: redis.cluster
 */
@Slf4j
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "redis.cluster")
public class RedisClusters {

    /**
     * Redis 主机地址
     */
    private String host = "localhost";

    /**
     * Redis 端口
     */
    private int port = 6379;

    /**
     * 连接超时时间（秒）
     */
    private int timeout = 10;

    /**
     * Redis 密码（可选）
     */
    private String password;

    /**
     * 数据库索引
     */
    private int database = 0;

    private ClientResources clientResources;
    private RedisClient redisClient;
    private StatefulRedisConnection<String, String> connection;

    @PostConstruct
    public void init() {
        log.info("Initializing Redis connection: {}:{}", host, port);

        clientResources = DefaultClientResources.builder()
                .ioThreadPoolSize(4)
                .computationThreadPoolSize(4)
                .build();

        RedisURI.Builder uriBuilder = RedisURI.builder()
                .withHost(host)
                .withPort(port)
                .withDatabase(database)
                .withTimeout(Duration.of(timeout, ChronoUnit.SECONDS));

        if (password != null && !password.isEmpty()) {
            uriBuilder.withPassword(password.toCharArray());
        }

        redisClient = RedisClient.create(clientResources, uriBuilder.build());
        connection = redisClient.connect();

        log.info("Redis connection established successfully");
    }

    @PreDestroy
    public void destroy() {
        log.info("Closing Redis connection");
        if (connection != null) {
            connection.close();
        }
        if (redisClient != null) {
            redisClient.shutdown();
        }
        if (clientResources != null) {
            clientResources.shutdown();
        }
    }

    /**
     * 获取共享的 Redis 连接
     * 注意：此连接是线程安全的，可以被多个线程共享
     */
    public StatefulRedisConnection<String, String> getConnection() {
        return connection;
    }

    /**
     * 创建新的独立连接（调用方负责关闭）
     */
    public StatefulRedisConnection<String, String> createNewConnection() {
        return redisClient.connect();
    }
}
