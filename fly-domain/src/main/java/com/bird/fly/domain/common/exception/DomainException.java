package com.bird.fly.domain.common.exception;

import lombok.Getter;

/**
 * 领域层业务异常
 * @author coder-zrl@qq.com
 * Created on 2023-12-06
 */
@Getter
public class DomainException extends RuntimeException {
    private final int errorCode;
    private final String errorMessage;

    public DomainException(int errorCode, String errorMessage) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public static DomainException of(int errorCode, String errorMessage) {
        return new DomainException(errorCode, errorMessage);
    }
}
