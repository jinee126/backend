package com.example.demo.security;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JWT 인증이 실제로 통과됐는지 확인하기 위한 엔드포인트.
 * <p>
 * 유효한 Cognito Access Token 으로 호출하면 파싱된 클레임을 그대로 돌려준다.
 * 토큰이 없거나 유효하지 않으면 SecurityConfig 설정에 의해 401 이 나므로 여기까지 오지 않는다.
 */
@RestController
public class MeController {

    @GetMapping("/api/v1/me")
    public Mono<Map<String, Object>> me(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("authenticated", true);
        result.put("sub", jwt.getSubject());                       // Cognito 사용자 고유 ID
        result.put("username", jwt.getClaimAsString("username"));  // cognito username
        result.put("tokenUse", jwt.getClaimAsString("token_use")); // "access" 여야 함
        result.put("clientId", jwt.getClaimAsString("client_id"));
        result.put("groups", jwt.getClaimAsStringList("cognito:groups")); // 권한 매핑에 쓰이는 그룹
        result.put("expiresAt", jwt.getExpiresAt());
        result.put("allClaims", jwt.getClaims());                  // 전체 클레임 (디버깅용)
        return Mono.just(result);
    }
}
