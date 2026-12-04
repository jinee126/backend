package com.example.demo.cognito.service;

import com.example.demo.cognito.dto.CognitoUserResponse;
import com.example.demo.common.CursorPageResponse;
import reactor.core.publisher.Mono;

/**
 * Cognito 사용자 조회/관리 서비스.
 */
public interface CognitoUserService {

    /**
     * 사용자 목록을 커서(토큰) 기반으로 조회한다.
     *
     * @param usernamePrefix username 접두사 필터. null/빈 값이면 필터 없이 전체 조회.
     *                       (Cognito ListUsers 는 접두사 {@code ^=} 만 지원하며 부분검색은 불가)
     * @param size           페이지 크기. Cognito ListUsers 의 Limit 최대값은 60 이다.
     * @param paginationToken 이전 응답에서 받은 다음 페이지 토큰. 첫 페이지면 null.
     * @return {@link CursorPageResponse} - content + 다음 토큰(nextPaginationToken) + isLast.
     */
    Mono<CursorPageResponse<CognitoUserResponse>> listUsers(String usernamePrefix, int size, String paginationToken);
}
