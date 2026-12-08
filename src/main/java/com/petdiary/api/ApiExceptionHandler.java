package com.petdiary.api;

import com.petdiary.exception.BizException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 异步接口异常：返回 JSON，避免前端拿到错误页 HTML。
 */
@RestControllerAdvice(basePackages = "com.petdiary.api")
public class ApiExceptionHandler {

    @ExceptionHandler(BizException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResult<Void> handleBiz(BizException e) {
        return ApiResult.fail(e.getMessage());
    }
}
