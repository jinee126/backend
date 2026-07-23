package com.example.demo.security;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Cognito Access Token 전용 추가 검증.
 * <p>
 * 서명/만료/발급자(issuer) 검증은 Spring Security 기본 검증기가 처리하고,
 * 여기서는 Cognito Access Token 에만 있는 두 가지를 추가로 확인한다.
 * <ul>
 *   <li>{@code token_use == "access"} : ID Token 이 아닌 Access Token 만 허용</li>
 *   <li>{@code client_id} : 특정 앱 클라이언트만 허용하고 싶을 때 (allowedClientId 가 비어있으면 검증 생략)</li>
 * </ul>
 * Access Token 은 {@code aud} 대신 {@code client_id} 클레임을 사용하므로 기본 audience 검증 대신 이 검증기를 쓴다.
 */
public class CognitoAccessTokenValidator implements OAuth2TokenValidator<Jwt> {

    private final String allowedClientId;

    public CognitoAccessTokenValidator(String allowedClientId) {
        this.allowedClientId = allowedClientId;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        String tokenUse = token.getClaimAsString("token_use");
        if (!"access".equals(tokenUse)) {
            return OAuth2TokenValidatorResult.failure(new OAuth2Error(
                    "invalid_token", "token_use 가 'access' 가 아닙니다: " + tokenUse, null));
        }

        if (allowedClientId != null && !allowedClientId.isBlank()) {
            String clientId = token.getClaimAsString("client_id");
            if (!allowedClientId.equals(clientId)) {
                return OAuth2TokenValidatorResult.failure(new OAuth2Error(
                        "invalid_token", "허용되지 않은 client_id 입니다.", null));
            }
        }

        return OAuth2TokenValidatorResult.success();
    }
}
