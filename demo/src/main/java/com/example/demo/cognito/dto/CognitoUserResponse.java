package com.example.demo.cognito.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Cognito 사용자 목록 응답 항목.
 * <p>
 * Cognito {@code UserType} 에서 프론트에 필요한 필드만 추려 담는다.
 * (email, name 등은 UserPool 의 속성 스키마에 따라 없을 수 있어 null 가능)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CognitoUserResponse {

    /** Cognito username (로그인 식별자, 보통 UUID 형태) */
    private String username;

    /** sub - 사용자 고유 ID (토큰의 sub 와 동일) */
    private String sub;

    private String email;

    private Boolean emailVerified;

    private String name;

    /** 사용자 상태 (예: CONFIRMED, FORCE_CHANGE_PASSWORD, UNCONFIRMED ...) */
    private String status;

    private Boolean enabled;

    private Instant createdAt;

    private Instant updatedAt;
}
