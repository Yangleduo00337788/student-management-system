package com.student.common.core.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        this(500, message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
    }

    public static BusinessException of(String message) {
        return new BusinessException(500, message);
    }

    public static BusinessException of(int code, String message) {
        return new BusinessException(code, message);
    }

    public static BusinessException unauthorized() {
        return new BusinessException(401, "未登录或Token已过期");
    }

    public static BusinessException forbidden() {
        return new BusinessException(403, "无权限访问");
    }

    public static BusinessException notFound() {
        return new BusinessException(404, "资源不存在");
    }

    public static BusinessException conflict(String message) {
        return new BusinessException(409, message);
    }
}
