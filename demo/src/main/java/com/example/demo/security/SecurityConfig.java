package com.example.demo.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtGrantedAuthoritiesConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AWS Cognito Access Token 검증을 위한 WebFlux(리액티브) 시큐리티 설정.
 * <p>
 * 백엔드는 토큰을 발급하지 않고, 프론트가 Authorization: Bearer {accessToken} 헤더로 보내는
 * Cognito Access Token 을 OAuth2 Resource Server 로 검증만 한다.
 * 공개키(JWKS)는 issuer-uri 로부터 자동으로 가져와 서명/만료/발급자를 검증한다.
 */
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity // @PreAuthorize 등 메서드 단위 인가를 쓰고 싶을 때
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            ReactiveJwtAuthenticationConverter jwtAuthenticationConverter) {

        http
                // REST API + Bearer 토큰 기반이므로 세션/CSRF/폼로그인/기본인증은 끈다. (stateless)
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(exchange -> exchange
                        // 프리플라이트(CORS) 요청은 인증 없이 통과
                        .pathMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                        // 공개 엔드포인트 (필요에 맞게 조정)
                        .pathMatchers("/actuator/health", "/actuator/info").permitAll()
                        // 관리자 전용 - Cognito 그룹 'admin' (→ ROLE_admin) 필요. 그룹명에 맞게 수정.
                        .pathMatchers("/api/v1/admin/**").hasRole("admin")
                        // 그 외 모든 요청은 유효한 Access Token 필요
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));

        return http.build();
    }

    /**
     * issuer-uri 로부터 JWKS 를 lazy 하게 가져오는 디코더.
     * 기본 검증(서명/만료/issuer)에 더해 Cognito Access Token 전용 검증(token_use, client_id)을 추가한다.
     */
    @Bean
    public ReactiveJwtDecoder reactiveJwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri,
            @Value("${cognito.allowed-client-id:}") String allowedClientId) {

        NimbusReactiveJwtDecoder decoder = NimbusReactiveJwtDecoder
                .withIssuerLocation(issuerUri)
                .build();

        OAuth2TokenValidator<Jwt> validator = new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuerUri),   // 만료 + issuer 기본 검증
                new CognitoAccessTokenValidator(allowedClientId));  // Cognito Access Token 전용 검증
        decoder.setJwtValidator(validator);

        return decoder;
    }

    /**
     * Cognito 의 {@code cognito:groups} 클레임을 Spring Security 권한(ROLE_*)으로 변환한다.
     * 예) 그룹 "admin" → 권한 "ROLE_admin" → hasRole("admin") 으로 인가 가능.
     */
    @Bean
    public ReactiveJwtAuthenticationConverter jwtAuthenticationConverter() {
        Converter<Jwt, Collection<GrantedAuthority>> groupsConverter = jwt -> {
            List<String> groups = jwt.getClaimAsStringList("cognito:groups");
            if (groups == null) {
                return List.of();
            }
            return groups.stream()
                    .map(group -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + group))
                    .collect(Collectors.toList());
        };

        ReactiveJwtAuthenticationConverter converter = new ReactiveJwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(
                new ReactiveJwtGrantedAuthoritiesConverterAdapter(groupsConverter));
        return converter;
    }
}
