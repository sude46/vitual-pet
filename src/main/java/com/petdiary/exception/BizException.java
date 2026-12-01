package com.petdiary.exception;

/**
 * 业务异常：由 Controller 捕获后展示给用户
 */
public class BizException extends RuntimeException {

    public BizException(String message) {
        super(message);
    }
}
