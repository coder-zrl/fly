package com.bird.fly.domain.user.entity;

import com.bird.fly.domain.user.enums.UserStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户领域实体
 * 纯领域对象，不包含任何持久化框架注解
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;

    private String username;

    private String password;

    private UserStatus status;

    /**
     * 业务方法：检查用户是否激活
     */
    public boolean isActive() {
        return UserStatus.ACTIVE.equals(this.status);
    }
}
