package com.bird.fly.application.user;

import com.bird.fly.application.user.assembler.UserAssembler;
import com.bird.fly.application.user.dto.request.UserLoginRequest;
import com.bird.fly.application.user.dto.request.UserRegisterRequest;
import com.bird.fly.application.user.dto.response.UserLoginResponse;
import com.bird.fly.application.user.dto.response.UserVO;
import com.bird.fly.domain.user.entity.LoginLog;
import com.bird.fly.domain.user.entity.User;
import com.bird.fly.domain.user.event.UserEventPublisher;
import com.bird.fly.domain.user.event.UserRegisteredEvent;
import com.bird.fly.domain.user.repository.LoginLogRepository;
import com.bird.fly.domain.user.repository.UserRepository;
import com.bird.fly.domain.user.service.UserDomainService;
import cn.dev33.satoken.stp.StpUtil;

import java.time.LocalDateTime;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户应用服务
 * 职责：编排领域服务、事务控制、DTO转换、调用外部服务
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Slf4j
@Service
public class UserApplicationService {

    @Autowired
    private UserDomainService userDomainService;

    @Autowired
    private UserEventPublisher userEventPublisher;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoginLogRepository loginLogRepository;

    /**
     * 用户注册
     */
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(UserRegisterRequest request) {
        // 1. 转换为领域对象
        User user = UserAssembler.toEntity(request);

        // 2. 调用领域服务完成注册
        User savedUser = userDomainService.register(user);

        // 3. 发送领域事件
        UserRegisteredEvent event = new UserRegisteredEvent(savedUser.getId(), savedUser.getUsername());
        userEventPublisher.publish(event);

        // 4. 转换为VO返回
        return UserAssembler.toVO(savedUser);
    }

    /**
     * 根据ID获取用户
     */
    public UserVO getById(Long userId) {
        User user = userDomainService.getById(userId);
        return user != null ? UserAssembler.toVO(user) : null;
    }

    /**
     * 测试 Redis 缓存
     */
    public void testRedisWithNameSpace(Long userId, String username) {
        userDomainService.testRedisWithNameSpace(userId, username);
    }

    /**
     * 用户登录
     * @param request 登录请求
     * @param loginIp 登录IP
     * @param userAgent 设备信息
     * @return 登录响应（包含 token）
     */
    @Transactional(rollbackFor = Exception.class)
    public UserLoginResponse login(UserLoginRequest request, String loginIp, String userAgent) {
        LocalDateTime now = LocalDateTime.now();

        // 1. 认证用户
        User user = userDomainService.authenticate(request.getUsername(), request.getPassword());

        // 2. Sa-Token 登录，生成 token
        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();

        // 3. 更新最后登录时间
        userRepository.updateLastLogin(user.getId(), now, loginIp);

        // 4. 记录登录成功日志
        saveLoginLog(user.getId(), loginIp, userAgent, "SUCCESS", null);

        return UserLoginResponse.builder()
                .token(token)
                .build();
    }

    private void saveLoginLog(Long userId, String loginIp, String userAgent, String result, String failReason) {
        LoginLog loginLog = LoginLog.builder()
                .userId(userId)
                .loginType("PASSWORD")
                .loginIp(loginIp)
                .loginDevice(userAgent)
                .loginResult(result)
                .failReason(failReason)
                .createdAt(LocalDateTime.now())
                .build();
        loginLogRepository.save(loginLog);
    }
}
