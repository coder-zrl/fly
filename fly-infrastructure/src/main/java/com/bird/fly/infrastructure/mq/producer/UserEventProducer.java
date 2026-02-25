package com.bird.fly.infrastructure.mq.producer;

import com.bird.fly.domain.user.event.UserEventPublisher;
import com.bird.fly.domain.user.event.UserRegisteredEvent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 用户事件生产者
 * 实现领域层定义的 UserEventPublisher 接口
 * Demo: 实际使用时注入 RocketMQTemplate 或 KafkaTemplate
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Slf4j
@Component
public class UserEventProducer implements UserEventPublisher {

    // @Autowired
    // private RocketMQTemplate rocketMQTemplate;  // RocketMQ 示例

    // @Autowired
    // private KafkaTemplate<String, Object> kafkaTemplate;  // Kafka 示例

    private static final String TOPIC = "user-topic";

    /**
     * 发布用户注册事件
     */
    @Override
    public void publish(UserRegisteredEvent event) {
        log.info("Publishing UserRegisteredEvent: userId={}, username={}",
                event.getUserId(), event.getUsername());

        // RocketMQ 示例:
        // rocketMQTemplate.convertAndSend(TOPIC, event);

        // Kafka 示例:
        // kafkaTemplate.send(TOPIC, event);

        // Demo: 仅打印日志
        log.info("Event published to topic [{}]: {}", TOPIC, event);
    }
}
