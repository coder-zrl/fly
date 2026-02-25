package com.bird.fly.infrastructure.persistence.user.po;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 登录日志持久化对象
 * @author coder-zrl@qq.com
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("t_user_login_log")
public class LoginLogPO {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long userId;

    private String loginType;

    private String loginIp;

    private String loginDevice;

    private String loginResult;

    private String failReason;

    private LocalDateTime createdAt;
}
