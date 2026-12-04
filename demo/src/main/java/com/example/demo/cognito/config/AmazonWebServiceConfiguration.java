package com.example.demo.cognito.config;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderAsyncClient;

/**
 * Cognito 관리 API 호출용 async 클라이언트 설정.
 * <p>
 * ⚠️ 이 클라이언트는 <b>인증(토큰 검증)과 무관</b>하다. 토큰 검증은 SecurityConfig 의 JWKS 로 처리한다.
 * 여기서는 서버에서 Cognito 사용자/그룹을 조회·관리(ListUsers, AdminAddUserToGroup 등)하는 용도로만 쓴다.
 * <p>
 * 자격증명: access-key 가 설정돼 있으면 정적 자격증명을, 비어 있으면 {@link DefaultCredentialsProvider}
 * (환경변수 / ECS·EC2 IAM Role 등)를 사용한다. AWS 인프라 위에서 돌 때는 키를 비우고 IAM Role 을 쓰는 것을 권장한다.
 */
@Slf4j
@Configuration
public class AmazonWebServiceConfiguration {

    private final CognitoIdentityProviderAsyncClient providerClient;

    public AmazonWebServiceConfiguration(
            @Value("${aws.access-key-id:}") String accessKeyId,
            @Value("${aws.secret-access-key:}") String secretAccessKey,
            @Value("${aws.region}") String region) {

        AwsCredentialsProvider credentialsProvider;
        if (accessKeyId != null && !accessKeyId.isBlank()) {
            // 주의: secret 값은 절대 로그로 남기지 않는다.
            credentialsProvider = StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey));
            log.info("Cognito async client: 정적 자격증명 사용 (accessKeyId 앞 4자리={}...)",
                    accessKeyId.substring(0, Math.min(4, accessKeyId.length())));
        } else {
            credentialsProvider = DefaultCredentialsProvider.create();
            log.info("Cognito async client: DefaultCredentialsProvider(IAM Role 등) 사용");
        }

        this.providerClient = CognitoIdentityProviderAsyncClient.builder()
                .region(Region.of(region))
                .credentialsProvider(credentialsProvider)
                .build();
    }

    @Bean
    public CognitoIdentityProviderAsyncClient cognitoIdentityProviderClient() {
        return this.providerClient;
    }

    @PreDestroy
    public void preDestroy() {
        providerClient.close();
    }
}
