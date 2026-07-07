package com.example.demo.common;

/**
 * 공통 API 응답 래퍼. (원본 Kotlin 의 ApiResult 대응)
 */
public record ApiResult<T>(
        boolean success,
        T data,
        String message
) {

    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(true, data, null);
    }

    public static <T> ApiResult<T> error(String message) {
        return new ApiResult<>(false, null, message);
    }
}
