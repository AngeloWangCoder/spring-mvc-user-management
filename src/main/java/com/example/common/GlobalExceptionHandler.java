package com.example.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 @RestControllerAdvice 是 Spring MVC提供的统一异常处理能力，后面Service里抛出的异常都会被这个类处理
 Controller 不用每个方法都 try/catch，异常会统一变成：
 {
     "code": 1,
     "message": "user not found",
     "data": null
 }
 但是要注意：GlobalExceptionHandler属于Web层，它能被扫描到，是因为它带了@RestControllerAdvice注解，会进入MVC子容器
 */

/**
 * 全局异常处理
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        e.printStackTrace();
        return Result.failure(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        e.printStackTrace();
        return Result.failure("服务器异常");
    }
}
