package com.bird.fly.common.exception;

import lombok.Getter;

/**
 * 统一业务异常
 * @author coder-zrl@qq.com
 */
@Getter
public class ServiceException extends RuntimeException {
    private final int code;
    private final String message;

    public ServiceException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public static ServiceException of(int code, String message) {
        return new ServiceException(code, message);
    }
}
