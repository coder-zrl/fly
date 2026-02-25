package com.bird.fly.interfaces.rpc.user;

import com.bird.fly.application.user.dto.response.UserVO;

/**
 * 用户 RPC 服务接口
 * Demo: 实际使用时可以基于 Dubbo/gRPC 等框架实现
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
public interface UserRpcService {

    /**
     * 根据ID获取用户
     * @param userId 用户ID
     * @return 用户信息
     */
    UserVO getById(Long userId);

    /**
     * 检查用户是否存在
     * @param userId 用户ID
     * @return 是否存在
     */
    boolean existsById(Long userId);
}
