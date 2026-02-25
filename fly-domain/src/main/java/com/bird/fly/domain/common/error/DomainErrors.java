package com.bird.fly.domain.common.error;

import com.bird.fly.domain.common.exception.DomainException;

/**
 * 领域层错误码定义
 * @author coder-zrl@qq.com
 * Created on 2023-12-06
 */
public enum DomainErrors {
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    INVALID_USER_STATUS(1003, "用户状态异常"),
    ;

    private final int errorCode;
    private final String errorMessage;

    DomainErrors(int errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public int getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public DomainException toException() {
        return DomainException.of(errorCode, errorMessage);
    }
}
