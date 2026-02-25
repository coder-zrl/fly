package com.bird.fly.interfaces.rpc.user;

import com.bird.fly.application.user.UserApplicationService;
import com.bird.fly.application.user.dto.response.UserVO;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户 RPC 服务实现
 * Demo: 实际使用时添加 @DubboService 或 @GrpcService 等注解
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Slf4j
@Service
// @DubboService  // Dubbo 示例
// @GrpcService   // gRPC 示例
public class UserRpcServiceImpl implements UserRpcService {

    @Autowired
    private UserApplicationService userApplicationService;

    @Override
    public UserVO getById(Long userId) {
        log.info("RPC call: getById, userId={}", userId);
        return userApplicationService.getById(userId);
    }

    @Override
    public boolean existsById(Long userId) {
        log.info("RPC call: existsById, userId={}", userId);
        UserVO user = userApplicationService.getById(userId);
        return user != null;
    }
}
