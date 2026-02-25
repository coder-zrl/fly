package com.bird.fly.domain.user.event;

/**
 * 用户事件发布器接口
 * 定义在领域层，由基础设施层实现
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
public interface UserEventPublisher {

    /**
     * 发布用户注册事件
     */
    void publish(UserRegisteredEvent event);
}
