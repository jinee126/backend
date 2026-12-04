package com.example.demo.cognito.service;

import com.example.demo.cognito.dto.CognitoUserResponse;
import com.example.demo.common.CursorPageResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderAsyncClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserType;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * {@link CognitoUserService} 구현. Cognito 관리 API(ListUsers)를 커서 방식으로 호출한다.
 */
@Slf4j
@Service
public class CognitoUserServiceImpl implements CognitoUserService {

    /** Cognito ListUsers Limit 최대값. */
    private static final int MAX_COGNITO_LIMIT = 60;

    private final CognitoIdentityProviderAsyncClient cognitoClient;
    private final String userPoolId;

    public CognitoUserServiceImpl(
            CognitoIdentityProviderAsyncClient cognitoClient,
            @Value("${cognito.user-pool-id}") String userPoolId) {
        this.cognitoClient = cognitoClient;
        this.userPoolId = userPoolId;
    }

    @Override
    public Mono<CursorPageResponse<CognitoUserResponse>> listUsers(
            String usernamePrefix, int size, String paginationToken) {

        int limit = Math.min(Math.max(size, 1), MAX_COGNITO_LIMIT);

        ListUsersRequest.Builder builder = ListUsersRequest.builder()
                .userPoolId(userPoolId)
                .limit(limit)
                .paginationToken(emptyToNull(paginationToken)); // 빈 문자열이면 null 처리(첫 페이지)

        // username 접두사 필터. 값이 있을 때만 적용. (Cognito 는 ^= 접두사만 지원)
        if (usernamePrefix != null && !usernamePrefix.isBlank()) {
            builder.filter("username ^= \"" + escapeFilterValue(usernamePrefix) + "\"");
        }

        return Mono.fromFuture(() -> cognitoClient.listUsers(builder.build()))
                .map(this::toCursorPage);
    }

    private CursorPageResponse<CognitoUserResponse> toCursorPage(ListUsersResponse response) {
        List<CognitoUserResponse> content = response.users().stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
        // paginationToken 이 null 이면 마지막 페이지. of(...) 안에서 isLast 를 계산한다.
        return CursorPageResponse.of(content, response.paginationToken());
    }

    private CognitoUserResponse toUserResponse(UserType user) {
        Map<String, String> attrs = user.attributes().stream()
                .collect(Collectors.toMap(AttributeType::name, AttributeType::value, (a, b) -> a));

        return CognitoUserResponse.builder()
                .username(user.username())
                .sub(attrs.get("sub"))
                .email(attrs.get("email"))
                .emailVerified(Boolean.parseBoolean(attrs.getOrDefault("email_verified", "false")))
                .name(attrs.get("name"))
                .status(user.userStatusAsString())
                .enabled(user.enabled())
                .createdAt(user.userCreateDate())
                .updatedAt(user.userLastModifiedDate())
                .build();
    }

    private static String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    /** 필터 문자열 인젝션 방지: 값 안의 큰따옴표를 이스케이프한다. */
    private static String escapeFilterValue(String value) {
        return value.replace("\"", "\\\"");
    }
}
