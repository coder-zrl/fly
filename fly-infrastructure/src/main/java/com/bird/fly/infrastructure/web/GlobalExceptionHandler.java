package com.bird.fly.infrastructure.web;

import com.bird.fly.domain.common.exception.DomainException;
import com.bird.fly.infrastructure.common.exception.ApiServiceException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;


/**
 * @author coder-zrl@qq.com
 * Created on 2023-12-06
 * 全局异常处理类
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理基础设施层异常
     */
    @ExceptionHandler(ApiServiceException.class)
    public ResponseEntity<ResponseView<Void>> handleApiServiceException(ApiServiceException e) {
        return new ResponseEntity<>(new ResponseView<>(e.getErrorCode(), e.getErrorMessage(), null),
                HttpStatus.BAD_REQUEST);
    }

    /**
     * 处理领域层异常
     */
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ResponseView<Void>> handleDomainException(DomainException e) {
        return new ResponseEntity<>(new ResponseView<>(e.getErrorCode(), e.getErrorMessage(), null),
                HttpStatus.BAD_REQUEST);
    }
}
