package com.bird.fly.infrastructure.web;

import cn.dev33.satoken.exception.NotLoginException;
import com.bird.fly.common.error.ServiceErrors;
import com.bird.fly.common.exception.ServiceException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


/**
 * @author coder-zrl@qq.com
 * Created on 2023-12-06
 * 全局异常处理类
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理统一业务异常
     */
    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<ResponseView<Void>> handleServiceException(ServiceException e) {
        return new ResponseEntity<>(new ResponseView<>(e.getCode(), e.getMessage(), null),
                HttpStatus.BAD_REQUEST);
    }

    /**
     * 处理 Sa-Token 未登录异常
     */
    @ExceptionHandler(NotLoginException.class)
    public ResponseView<Void> handleNotLoginException(NotLoginException e) {
        ServiceErrors error = ServiceErrors.UNAUTHORIZED;
        return new ResponseView<>(error.getCode(), error.getMessage(), null);
    }
}
