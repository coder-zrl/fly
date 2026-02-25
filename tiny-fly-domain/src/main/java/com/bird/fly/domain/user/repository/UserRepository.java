package com.bird.fly.domain.user.repository;

import com.bird.fly.domain.user.entity.User;

import java.time.LocalDateTime;

/**
 * 用户仓储接口
 * 定义在领域层，实现在基础设施层
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
public interface UserRepository {

    /**
     * 保存用户
     */
    User save(User user);

    /**
     * 根据ID查询
     */
    User findById(Long id);

    /**
     * 根据用户名查询
     */
    User findByUsername(String username);

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查用户是否在缓存中
     */
    boolean existsInCache(Long userId, String username);

    /**
     * 更新最后登录信息
     */
    void updateLastLogin(Long userId, LocalDateTime loginTime, String loginIp);
}
