package com.bird.fly.common.error;

import com.bird.fly.common.exception.ServiceException;

/**
 * 统一错误码定义
 * @author coder-zrl@qq.com
 */
public enum ServiceErrors {
    // ==================== 通用错误码 (1-999) ====================
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    DISTRIBUTED_LOCK_FAILED(500, "分布式锁加锁失败"),

    // ==================== 用户模块错误码 (1001-1999) ====================
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    INVALID_USER_STATUS(1003, "用户状态异常"),
    USER_PASSWORD_ERROR(1004, "用户名或密码错误"),
    USER_LOCKED(1005, "用户已被锁定"),
    USER_INACTIVE(1006, "用户未激活"),
    ;

    private final int code;
    private final String message;

    ServiceErrors(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    /**
     * 转换为异常
     */
    public ServiceException toException() {
        return new ServiceException(code, message);
    }
}
