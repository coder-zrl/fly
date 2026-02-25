package com.bird.fly.domain.user.service;

import com.bird.fly.common.error.ServiceErrors;
import com.bird.fly.domain.user.entity.User;
import com.bird.fly.domain.user.enums.UserStatus;
import com.bird.fly.domain.user.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户领域服务
 * 职责：核心业务规则、领域逻辑
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Slf4j
@Service
public class UserDomainService {

    @Autowired
    private UserRepository userRepository;

    /**
     * 用户注册
     * 包含业务规则校验
     */
    public User register(User user) {
        // 业务规则：用户名不能重复
        if (userRepository.existsByUsername(user.getUsername())) {
            throw ServiceErrors.USER_ALREADY_EXISTS.toException();
        }

        // 设置默认状态
        user.setStatus(UserStatus.ACTIVE);

        // 持久化
        return userRepository.save(user);
    }

    /**
     * 根据ID获取用户
     */
    public User getById(Long userId) {
        return userRepository.findById(userId);
    }

    /**
     * 根据用户名获取用户
     */
    public User getByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 用户登录认证
     * @param username 用户名
     * @param rawPassword 明文密码
     * @return 认证通过的用户
     */
    public User authenticate(String username, String rawPassword) {
        // 1. 查询用户
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw ServiceErrors.USER_PASSWORD_ERROR.toException();
        }

        // 2. 校验密码（明文比对，后续可改为 BCrypt）
        if (!user.getPassword().equals(rawPassword)) {
            throw ServiceErrors.USER_PASSWORD_ERROR.toException();
        }

        // 3. 检查用户状态
        if (UserStatus.LOCKED.equals(user.getStatus())) {
            throw ServiceErrors.USER_LOCKED.toException();
        }
        if (UserStatus.INACTIVE.equals(user.getStatus())) {
            throw ServiceErrors.USER_INACTIVE.toException();
        }

        return user;
    }

    /**
     * 测试 Redis 缓存
     */
    public void testRedisWithNameSpace(Long userId, String username) {
        boolean exists = userRepository.existsInCache(userId, username);
        log.info("User exists in cache: {}", exists);
    }
}
