package com.bird.fly.domain.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户状态枚举
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Getter
@AllArgsConstructor
public enum UserStatus {

    INACTIVE(0, "未激活"),
    ACTIVE(1, "已激活"),
    DISABLED(2, "已禁用"),
    LOCKED(3, "已锁定");

    private final int code;
    private final String desc;

    public static UserStatus of(int code) {
        for (UserStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
