package com.example.demo.ann.service;

import com.example.demo.common.ErrorCode;

/**
 * 안내문구 도메인 예외. {@link ErrorCode} 를 담아 전역 핸들러에서 응답으로 변환한다. ({@code MenuException} 동일)
 */
public class AnnException extends RuntimeException {

    private final ErrorCode errorCode;

    public AnnException(ErrorCode errorCode, String detail) {
        super(detail);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
