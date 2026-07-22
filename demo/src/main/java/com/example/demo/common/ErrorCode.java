package com.example.demo.common;

import org.springframework.http.HttpStatus;

/**
 * 에러 코드 정의. (원본 Kotlin 의 ErrorCode 대응)
 * <p>
 * {@link ApiResult#error(ErrorCode, String)} 에서 사용된다.
 * 각 코드는 HTTP status, 프론트와 약속한 문자열 code, 사용자 메시지를 가진다.
 */
public enum ErrorCode {

    // 공통
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_500", "서버 내부 오류가 발생했습니다."),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON_400", "잘못된 요청입니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "COMMON_404", "리소스를 찾을 수 없습니다."),

    // 인증/인가
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH_401", "인증이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "AUTH_403", "접근 권한이 없습니다."),

    // 도메인 - Role
    ROLE_NOT_FOUND(HttpStatus.NOT_FOUND, "ROLE_404", "해당 Role 을 찾을 수 없습니다."),

    // 도메인 - Menu
    MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "MENU_404", "해당 메뉴를 찾을 수 없습니다."),
    MENU_DUPLICATE_KEY(HttpStatus.BAD_REQUEST, "MENU_400_1", "이미 존재하는 메뉴 키입니다."),
    MENU_HAS_CHILDREN(HttpStatus.BAD_REQUEST, "MENU_400_2", "하위 메뉴가 있어 삭제할 수 없습니다.");

    private final HttpStatus httpStatusCode;
    private final String code;
    private final String message;

    ErrorCode(HttpStatus httpStatusCode, String code, String message) {
        this.httpStatusCode = httpStatusCode;
        this.code = code;
        this.message = message;
    }

    public HttpStatus getHttpStatusCode() {
        return httpStatusCode;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
