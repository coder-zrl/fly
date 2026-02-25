package com.bird.fly.infrastructure.persistence.user.cache;

import com.bird.fly.infrastructure.redis.RedisNameSpace;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 用户缓存
 * @author coder-zrl@qq.com
 * Created on 2023-12-11
 */
@Slf4j
@Component
public class UserCache {

    /**
     * 检查用户是否在缓存中
     */
    public boolean exists(Long userId, String username) {
        String key = genUserCacheKey(userId, username);
        return RedisNameSpace.USER.getSyncClient().exists(key) == 1;
    }

    /**
     * 生成缓存 Key
     */
    private String genUserCacheKey(Long userId, String username) {
        return RedisNameSpace.USER.toRedisKey(userId, username);
    }
}
