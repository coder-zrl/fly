package com.bird.fly.application.user;

import com.bird.fly.application.user.assembler.UserAssembler;
import com.bird.fly.application.user.dto.request.UserRegisterRequest;
import com.bird.fly.application.user.dto.response.UserVO;
import com.bird.fly.domain.user.entity.User;
import com.bird.fly.domain.user.event.UserEventPublisher;
import com.bird.fly.domain.user.event.UserRegisteredEvent;
import com.bird.fly.domain.user.service.UserDomainService;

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
}
