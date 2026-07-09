package com.example.demo.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.time.Instant;

/**
 * 공통 API 응답 래퍼. (원본 Kotlin 의 ApiResult 대응)
 * <p>
 * 프론트엔드와의 통신 규약(JSON 스키마):
 * <pre>
 * {
 *   "data": ...,           // 성공 시 payload (실패 시 null)
 *   "success": true,       // 성공 여부
 *   "status": 200,         // HTTP status code
 *   "message": "...",      // 부가 메시지 (nullable)
 *   "error": {             // 실패 시에만 존재 (성공 시 null)
 *     "errorCode": "...",
 *     "details": "..."
 *   },
 *   "timestamp": "2026-07-09T00:00:00Z"
 * }
 * </pre>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResult<T> {

    private T data;
    private boolean success;
    private int status;
    private String message;
    private ErrorDetail error;
    private String timestamp;

    /** timestamp 를 자동으로 채워주는 보조 생성자. */
    public ApiResult(T data, boolean success, int status, String message, ErrorDetail error) {
        this(data, success, status, message, error, Instant.now().toString());
    }

    public static <T> ResponseEntity<ApiResult<T>> success(T data) {
        return success(data, HttpStatus.OK);
    }

    public static <T> ResponseEntity<ApiResult<T>> success(T data, HttpStatus httpStatus) {
        return ResponseEntity.status(httpStatus)
                .body(new ApiResult<>(data, true, httpStatus.value(), null, null));
    }

    public static ResponseEntity<ApiResult<Void>> success(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus)
                .body(new ApiResult<>(null, true, httpStatus.value(), message, null));
    }

    public static <T> ResponseEntity<ApiResult<T>> error(ErrorCode code) {
        return error(code, null);
    }

    public static <T> ResponseEntity<ApiResult<T>> error(ErrorCode code, String details) {
        return ResponseEntity.status(code.getHttpStatusCode())
                .contentType(MediaType.APPLICATION_JSON) // 에러는 무조건 JSON!
                .body(new ApiResult<>(
                        null,
                        false,
                        code.getHttpStatusCode().value(),
                        code.getMessage(),
                        new ErrorDetail(code.getCode(), details)));
    }

    /** 에러 상세. (원본 Kotlin 의 ErrorDetail 대응) */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorDetail {
        private String errorCode;
        private String details;
    }
}
