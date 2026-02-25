package com.bird.fly.domain.user.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 登录日志领域实体
 * @author coder-zrl@qq.com
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginLog {

    private Long id;

    /**
     * 用户ID（登录失败且用户不存在时可为 null）
     */
    private Long userId;

    /**
     * 登录类型：PASSWORD, SMS, OAUTH
     */
    private String loginType;

    /**
     * 登录IP
     */
    private String loginIp;

    /**
     * 登录设备信息（User-Agent）
     */
    private String loginDevice;

    /**
     * 登录结果：SUCCESS, FAIL
     */
    private String loginResult;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
