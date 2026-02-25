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
 * 用户持久化对象
 * 包含数据库映射注解，用于 MyBatis-Flex
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("user")
public class UserPO {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String username;

    private String password;

    /**
     * 用户状态：ACTIVE, INACTIVE, LOCKED
     */
    private String status;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginAt;

    /**
     * 最后登录IP
     */
    private String lastLoginIp;
}
