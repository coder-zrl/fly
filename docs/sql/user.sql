-- ============================================
-- 用户领域 - 数据库表结构
-- ============================================

-- 用户表
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`      VARCHAR(64)     NOT NULL COMMENT '用户名（唯一）',
    `password`      VARCHAR(256)    NOT NULL COMMENT '密码（加密存储）',
    `nickname`      VARCHAR(64)     DEFAULT NULL COMMENT '昵称',
    `email`         VARCHAR(128)    DEFAULT NULL COMMENT '邮箱',
    `phone`         VARCHAR(20)     DEFAULT NULL COMMENT '手机号',
    `avatar`        VARCHAR(512)    DEFAULT NULL COMMENT '头像URL',
    `status`        VARCHAR(20)     NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING-待激活, ACTIVE-正常, LOCKED-锁定, DELETED-已删除',
    `last_login_at` DATETIME        DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(64)     DEFAULT NULL COMMENT '最后登录IP',
    `created_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 用户登录日志表
DROP TABLE IF EXISTS `t_user_login_log`;
CREATE TABLE `t_user_login_log` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`       BIGINT          NOT NULL COMMENT '用户ID',
    `login_type`    VARCHAR(20)     NOT NULL COMMENT '登录类型: PASSWORD-密码, SMS-短信, OAUTH-第三方',
    `login_ip`      VARCHAR(64)     DEFAULT NULL COMMENT '登录IP',
    `login_device`  VARCHAR(256)    DEFAULT NULL COMMENT '登录设备信息',
    `login_result`  VARCHAR(20)     NOT NULL COMMENT '登录结果: SUCCESS-成功, FAIL-失败',
    `fail_reason`   VARCHAR(256)    DEFAULT NULL COMMENT '失败原因',
    `created_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户登录日志表';
