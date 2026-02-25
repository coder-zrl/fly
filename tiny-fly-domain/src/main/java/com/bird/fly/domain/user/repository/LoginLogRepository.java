package com.bird.fly.domain.user.repository;

import com.bird.fly.domain.user.entity.LoginLog;

/**
 * 登录日志仓储接口
 * @author coder-zrl@qq.com
 */
public interface LoginLogRepository {

    /**
     * 保存登录日志
     */
    LoginLog save(LoginLog loginLog);
}
