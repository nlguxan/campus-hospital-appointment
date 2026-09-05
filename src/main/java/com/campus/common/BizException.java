package com.campus.common;

/**
 * 业务异常：用于抛出可被 GlobalExceptionHandler 拦截并转换为统一响应的业务错误。
 */
public class BizException extends RuntimeException {

    public BizException(String message) {
        super(message);
    }
}
