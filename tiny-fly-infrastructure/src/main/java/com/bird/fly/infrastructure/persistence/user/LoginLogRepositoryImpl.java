package com.bird.fly.infrastructure.persistence.user;

import com.bird.fly.domain.user.entity.LoginLog;
import com.bird.fly.domain.user.repository.LoginLogRepository;
import com.bird.fly.infrastructure.persistence.user.po.LoginLogPO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * 登录日志仓储实现
 * @author coder-zrl@qq.com
 */
@Repository
public class LoginLogRepositoryImpl implements LoginLogRepository {

    @Autowired
    private LoginLogMapper loginLogMapper;

    @Override
    public LoginLog save(LoginLog loginLog) {
        LoginLogPO po = toPO(loginLog);
        loginLogMapper.insert(po);
        loginLog.setId(po.getId());
        return loginLog;
    }

    private LoginLogPO toPO(LoginLog entity) {
        if (entity == null) {
            return null;
        }
        return LoginLogPO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .loginType(entity.getLoginType())
                .loginIp(entity.getLoginIp())
                .loginDevice(entity.getLoginDevice())
                .loginResult(entity.getLoginResult())
                .failReason(entity.getFailReason())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
