package com.student.common.core.base;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    private int code;
    private String message;
    private T data;
    private long timestamp;

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = "success";
        result.data = data;
        result.timestamp = System.currentTimeMillis();
        return result;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = message;
        result.data = data;
        result.timestamp = System.currentTimeMillis();
        return result;
    }

    public static <T> Result<T> failed(int code, String message) {
        Result<T> result = new Result<>();
        result.code = code;
        result.message = message;
        result.timestamp = System.currentTimeMillis();
        return result;
    }

    public static <T> Result<T> failed(String message) {
        return failed(500, message);
    }

    public static <T> Result<T> error(String message) {
        return failed(500, message);
    }

    public static <T> Result<T> forbidden() {
        return failed(403, "无权限访问");
    }

    public static <T> Result<T> unauthorized() {
        return failed(401, "未登录或Token已过期");
    }

    public static <T> Result<T> notFound() {
        return failed(404, "资源不存在");
    }

    public static <T> Result<T> validateFailed(String message) {
        return failed(400, message);
    }
}
