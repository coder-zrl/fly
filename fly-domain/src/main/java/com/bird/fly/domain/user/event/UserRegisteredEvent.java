package com.bird.fly.domain.user.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户注册领域事件
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisteredEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 事件发生时间
     */
    private LocalDateTime occurredAt;

    public UserRegisteredEvent(Long userId, String username) {
        this.userId = userId;
        this.username = username;
        this.occurredAt = LocalDateTime.now();
    }
}
