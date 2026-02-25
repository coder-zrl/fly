package com.bird.fly.interfaces.mq.consumer;

import com.bird.fly.application.user.UserApplicationService;
import com.bird.fly.domain.user.event.UserRegisteredEvent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用户事件消费者
 * Demo: 实际使用时添加 @RocketMQMessageListener 或 @KafkaListener 等注解
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Slf4j
@Component
// @RocketMQMessageListener(topic = "user-topic", consumerGroup = "user-consumer-group")  // RocketMQ 示例
// @KafkaListener(topics = "user-topic", groupId = "user-consumer-group")                 // Kafka 示例
public class UserEventConsumer {

    @Autowired
    private UserApplicationService userApplicationService;

    /**
     * 消费用户注册事件
     * Demo: 实际使用时由 MQ 框架回调
     */
    // @Override  // RocketMQ: implements RocketMQListener<UserRegisteredEvent>
    public void onMessage(UserRegisteredEvent event) {
        log.info("Received UserRegisteredEvent: userId={}, username={}",
                event.getUserId(), event.getUsername());

        // 处理业务逻辑，例如：
        // 1. 发送欢迎邮件
        // 2. 初始化用户积分
        // 3. 推送新用户通知
        handleUserRegistered(event);
    }

    private void handleUserRegistered(UserRegisteredEvent event) {
        log.info("Processing user registered event for userId={}", event.getUserId());
        // TODO: 实现具体业务逻辑
    }
}
