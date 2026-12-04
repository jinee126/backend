package com.example.demo.cognito.controller;

import com.example.demo.cognito.dto.CognitoUserResponse;
import com.example.demo.cognito.service.CognitoUserService;
import com.example.demo.common.ApiResult;
import com.example.demo.common.CursorPageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Cognito 사용자 관리 API.
 * <p>
 * {@code /api/v1/admin/**} 경로는 SecurityConfig 에서 ROLE_admin(Cognito 그룹 admin) 을 요구한다.
 */
@RestController
public class CognitoUserController {

    private final CognitoUserService cognitoUserService;

    public CognitoUserController(CognitoUserService cognitoUserService) {
        this.cognitoUserService = cognitoUserService;
    }

    /**
     * 사용자 목록 조회 (커서 기반).
     * 예) 첫 페이지:      GET /api/v1/admin/users?size=20
     *     username 검색: GET /api/v1/admin/users?username=kim&size=20
     *     다음 페이지:    GET /api/v1/admin/users?size=20&paginationToken={이전 응답의 nextPaginationToken}
     */
    @GetMapping("/api/v1/admin/users")
    public Mono<ResponseEntity<ApiResult<CursorPageResponse<CognitoUserResponse>>>> listUsers(
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "size", defaultValue = "20") int size,
            @RequestParam(value = "paginationToken", required = false) String paginationToken) {
        return cognitoUserService.listUsers(username, size, paginationToken)
                .map(ApiResult::success);
    }
}
