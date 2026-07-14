package com.example.demo.menu.service;

import com.example.demo.common.ErrorCode;

/**
 * 메뉴 관리(CRUD) 도메인 예외. {@link ErrorCode} 를 담아 전역 핸들러에서 응답으로 변환한다.
 */
public class MenuException extends RuntimeException {

    private final ErrorCode errorCode;

    public MenuException(ErrorCode errorCode, String detail) {
        super(detail);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
